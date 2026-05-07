using Microsoft.Data.Sqlite;

var builder = WebApplication.CreateBuilder(args);
builder.WebHost.UseUrls("http://0.0.0.0:5000");

builder.Services.AddEndpointsApiExplorer();
builder.Services.AddCors(options =>
{
    options.AddDefaultPolicy(policy =>
        policy.AllowAnyHeader().AllowAnyMethod().AllowAnyOrigin());
});

var databasePath = Path.Combine(builder.Environment.ContentRootPath, "autoservice.db");
var connectionString = $"Data Source={databasePath}";

InitializeDatabase(connectionString);

var app = builder.Build();

app.UseCors();

app.MapGet("/api/orders", () =>
{
    using var connection = new SqliteConnection(connectionString);
    connection.Open();

    var command = connection.CreateCommand();
    command.CommandText = """
        SELECT id, title, clientName, carModel, status, priority, employeeId, plannedDate
        FROM orders
        ORDER BY plannedDate
        """;

    using var reader = command.ExecuteReader();
    var items = new List<OrderDto>();
    while (reader.Read())
    {
        items.Add(new OrderDto(
            reader.GetInt32(0),
            reader.GetString(1),
            reader.GetString(2),
            reader.GetString(3),
            reader.GetString(4),
            reader.GetString(5),
            reader.GetInt32(6),
            reader.GetString(7)
        ));
    }

    return Results.Ok(items);
});

app.MapGet("/api/employees", () =>
{
    using var connection = new SqliteConnection(connectionString);
    connection.Open();

    var command = connection.CreateCommand();
    command.CommandText = """
        SELECT id, name, position, workload
        FROM employees
        ORDER BY name
        """;

    using var reader = command.ExecuteReader();
    var items = new List<EmployeeDto>();
    while (reader.Read())
    {
        items.Add(new EmployeeDto(
            reader.GetInt32(0),
            reader.GetString(1),
            reader.GetString(2),
            reader.GetInt32(3)
        ));
    }

    return Results.Ok(items);
});

app.MapGet("/api/parts", () =>
{
    using var connection = new SqliteConnection(connectionString);
    connection.Open();

    var command = connection.CreateCommand();
    command.CommandText = """
        SELECT id, name, quantity, minQuantity
        FROM parts
        ORDER BY name
        """;

    using var reader = command.ExecuteReader();
    var items = new List<PartDto>();
    while (reader.Read())
    {
        items.Add(new PartDto(
            reader.GetInt32(0),
            reader.GetString(1),
            reader.GetInt32(2),
            reader.GetInt32(3)
        ));
    }

    return Results.Ok(items);
});

app.MapGet("/api/dashboard", () =>
{
    using var connection = new SqliteConnection(connectionString);
    connection.Open();

    int activeOrders = ScalarInt(connection, "SELECT COUNT(*) FROM orders WHERE status <> 'Готово'");
    int doneOrders = ScalarInt(connection, "SELECT COUNT(*) FROM orders WHERE status = 'Готово'");
    int employees = ScalarInt(connection, "SELECT COUNT(*) FROM employees");
    int lowStock = ScalarInt(connection, "SELECT COUNT(*) FROM parts WHERE quantity <= minQuantity");

    return Results.Ok(new DashboardDto(activeOrders, doneOrders, employees, lowStock));
});

app.MapPost("/api/orders", (CreateOrderRequest request) =>
{
    if (string.IsNullOrWhiteSpace(request.Title) ||
        string.IsNullOrWhiteSpace(request.ClientName) ||
        string.IsNullOrWhiteSpace(request.CarModel) ||
        string.IsNullOrWhiteSpace(request.PlannedDate))
    {
        return Results.BadRequest(new { message = "Не заполнены обязательные поля" });
    }

    using var connection = new SqliteConnection(connectionString);
    connection.Open();

    var command = connection.CreateCommand();
    command.CommandText = """
        INSERT INTO orders (title, clientName, carModel, status, priority, employeeId, plannedDate)
        VALUES ($title, $clientName, $carModel, $status, $priority, $employeeId, $plannedDate);
        SELECT last_insert_rowid();
        """;
    command.Parameters.AddWithValue("$title", request.Title);
    command.Parameters.AddWithValue("$clientName", request.ClientName);
    command.Parameters.AddWithValue("$carModel", request.CarModel);
    command.Parameters.AddWithValue("$status", "Новый");
    command.Parameters.AddWithValue("$priority", request.Priority ?? "Средний");
    command.Parameters.AddWithValue("$employeeId", request.EmployeeId);
    command.Parameters.AddWithValue("$plannedDate", request.PlannedDate);

    var id = Convert.ToInt32((long)command.ExecuteScalar()!);
    var created = GetOrderById(connection, id);

    return Results.Created($"/api/orders/{id}", created);
});

app.MapPatch("/api/orders/{id:int}", (int id, UpdateOrderStatusRequest request) =>
{
    using var connection = new SqliteConnection(connectionString);
    connection.Open();

    var existing = GetOrderById(connection, id);
    if (existing is null)
    {
        return Results.NotFound(new { message = "Наряд не найден" });
    }

    var command = connection.CreateCommand();
    command.CommandText = """
        UPDATE orders
        SET status = $status
        WHERE id = $id
        """;
    command.Parameters.AddWithValue("$status", string.IsNullOrWhiteSpace(request.Status) ? existing.Status : request.Status);
    command.Parameters.AddWithValue("$id", id);
    command.ExecuteNonQuery();

    return Results.Ok(GetOrderById(connection, id));
});

app.Run();

static int ScalarInt(SqliteConnection connection, string sql)
{
    var command = connection.CreateCommand();
    command.CommandText = sql;
    return Convert.ToInt32((long)command.ExecuteScalar()!);
}

static OrderDto? GetOrderById(SqliteConnection connection, int id)
{
    var command = connection.CreateCommand();
    command.CommandText = """
        SELECT id, title, clientName, carModel, status, priority, employeeId, plannedDate
        FROM orders
        WHERE id = $id
        """;
    command.Parameters.AddWithValue("$id", id);

    using var reader = command.ExecuteReader();
    if (!reader.Read())
    {
        return null;
    }

    return new OrderDto(
        reader.GetInt32(0),
        reader.GetString(1),
        reader.GetString(2),
        reader.GetString(3),
        reader.GetString(4),
        reader.GetString(5),
        reader.GetInt32(6),
        reader.GetString(7)
    );
}

static void InitializeDatabase(string connectionString)
{
    using var connection = new SqliteConnection(connectionString);
    connection.Open();

    var command = connection.CreateCommand();
    command.CommandText = """
        CREATE TABLE IF NOT EXISTS employees (
            id INTEGER PRIMARY KEY,
            name TEXT NOT NULL,
            position TEXT NOT NULL,
            workload INTEGER NOT NULL
        );

        CREATE TABLE IF NOT EXISTS orders (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            clientName TEXT NOT NULL,
            carModel TEXT NOT NULL,
            status TEXT NOT NULL,
            priority TEXT NOT NULL,
            employeeId INTEGER NOT NULL,
            plannedDate TEXT NOT NULL
        );

        CREATE TABLE IF NOT EXISTS parts (
            id INTEGER PRIMARY KEY,
            name TEXT NOT NULL,
            quantity INTEGER NOT NULL,
            minQuantity INTEGER NOT NULL
        );
        """;
    command.ExecuteNonQuery();

    if (ScalarInt(connection, "SELECT COUNT(*) FROM employees") == 0)
    {
        SeedEmployees(connection);
    }

    if (ScalarInt(connection, "SELECT COUNT(*) FROM orders") == 0)
    {
        SeedOrders(connection);
    }

    if (ScalarInt(connection, "SELECT COUNT(*) FROM parts") == 0)
    {
        SeedParts(connection);
    }
}

static void SeedEmployees(SqliteConnection connection)
{
    var items = new[]
    {
        new EmployeeDto(1, "Иван Петров", "Мастер-приемщик", 75),
        new EmployeeDto(2, "Сергей Орлов", "Автомеханик", 60),
        new EmployeeDto(3, "Алексей Ким", "Автоэлектрик", 40),
        new EmployeeDto(4, "Денис Фролов", "Диагност", 55)
    };

    foreach (var item in items)
    {
        var command = connection.CreateCommand();
        command.CommandText = """
            INSERT INTO employees (id, name, position, workload)
            VALUES ($id, $name, $position, $workload)
            """;
        command.Parameters.AddWithValue("$id", item.Id);
        command.Parameters.AddWithValue("$name", item.Name);
        command.Parameters.AddWithValue("$position", item.Position);
        command.Parameters.AddWithValue("$workload", item.Workload);
        command.ExecuteNonQuery();
    }
}

static void SeedOrders(SqliteConnection connection)
{
    var items = new[]
    {
        new OrderDto(0, "Замена масла и фильтров", "Андрей Смирнов", "Kia Rio", "Новый", "Средний", 1, "2026-05-10"),
        new OrderDto(0, "Диагностика тормозной системы", "Олег Иванов", "Skoda Octavia", "В работе", "Высокий", 2, "2026-05-09"),
        new OrderDto(0, "Проверка электрики салона", "Марина Козлова", "Hyundai Solaris", "Готово", "Низкий", 3, "2026-05-08"),
        new OrderDto(0, "Компьютерная диагностика двигателя", "Виктор Павлов", "Volkswagen Polo", "В работе", "Высокий", 4, "2026-05-11")
    };

    foreach (var item in items)
    {
        var command = connection.CreateCommand();
        command.CommandText = """
            INSERT INTO orders (title, clientName, carModel, status, priority, employeeId, plannedDate)
            VALUES ($title, $clientName, $carModel, $status, $priority, $employeeId, $plannedDate)
            """;
        command.Parameters.AddWithValue("$title", item.Title);
        command.Parameters.AddWithValue("$clientName", item.ClientName);
        command.Parameters.AddWithValue("$carModel", item.CarModel);
        command.Parameters.AddWithValue("$status", item.Status);
        command.Parameters.AddWithValue("$priority", item.Priority);
        command.Parameters.AddWithValue("$employeeId", item.EmployeeId);
        command.Parameters.AddWithValue("$plannedDate", item.PlannedDate);
        command.ExecuteNonQuery();
    }
}

static void SeedParts(SqliteConnection connection)
{
    var items = new[]
    {
        new PartDto(1, "Масляный фильтр", 12, 4),
        new PartDto(2, "Тормозные колодки", 8, 2),
        new PartDto(3, "Свечи зажигания", 20, 6),
        new PartDto(4, "Лампа ближнего света", 5, 3)
    };

    foreach (var item in items)
    {
        var command = connection.CreateCommand();
        command.CommandText = """
            INSERT INTO parts (id, name, quantity, minQuantity)
            VALUES ($id, $name, $quantity, $minQuantity)
            """;
        command.Parameters.AddWithValue("$id", item.Id);
        command.Parameters.AddWithValue("$name", item.Name);
        command.Parameters.AddWithValue("$quantity", item.Quantity);
        command.Parameters.AddWithValue("$minQuantity", item.MinQuantity);
        command.ExecuteNonQuery();
    }
}

record EmployeeDto(int Id, string Name, string Position, int Workload);
record PartDto(int Id, string Name, int Quantity, int MinQuantity);
record OrderDto(int Id, string Title, string ClientName, string CarModel, string Status, string Priority, int EmployeeId, string PlannedDate);
record DashboardDto(int ActiveOrders, int DoneOrders, int Employees, int LowStock);
record CreateOrderRequest(string Title, string ClientName, string CarModel, string? Priority, int EmployeeId, string PlannedDate);
record UpdateOrderStatusRequest(string Status);
