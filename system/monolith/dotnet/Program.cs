// optivem-sample:begin
using Microsoft.EntityFrameworkCore;
// optivem-sample:end
using MyCompany.MyGreeter.Monolith.Api.Exception;
using MyCompany.MyGreeter.Monolith.Api.Observability;
// optivem-sample:begin
using MyCompany.MyGreeter.Monolith.Core.Services;
using MyCompany.MyGreeter.Monolith.Core.Services.External;
using MyCompany.MyGreeter.Monolith.Data;
// optivem-sample:end

var builder = WebApplication.CreateBuilder(args);
// optivem-sample:begin
builder.Configuration.AddInMemoryCollection(Environment.GetEnvironmentVariable("JSONPLACEHOLDER_API_URL") is { Length: > 0 } jsonPlaceholderUrl
    ? new Dictionary<string, string?> { ["JsonPlaceholder:Url"] = jsonPlaceholderUrl }
    : new Dictionary<string, string?>());
// optivem-sample:end

// Structured JSON logs.
builder.AddMyGreeterLogging();

// Add services to the container.
builder.Services.AddRazorPages();
// optivem-sample:begin
builder.Services.Configure<Microsoft.AspNetCore.Mvc.RazorPages.RazorPagesOptions>(options => options.Conventions.AddPageRoute("/Index", "greetings"));
// optivem-sample:end
builder.Services.AddControllers();
builder.Services.AddHttpClient();

// Configure JSON serialization
builder.Services.Configure<Microsoft.AspNetCore.Http.Json.JsonOptions>(options =>
{
    options.SerializerOptions.Converters.Add(new System.Text.Json.Serialization.JsonStringEnumConverter());
});
builder.Services.Configure<Microsoft.AspNetCore.Mvc.JsonOptions>(options =>
{
    options.JsonSerializerOptions.Converters.Add(new System.Text.Json.Serialization.JsonStringEnumConverter());
});

// Suppress default model validation response
builder.Services.Configure<Microsoft.AspNetCore.Mvc.ApiBehaviorOptions>(options =>
{
    options.SuppressModelStateInvalidFilter = true;
});

// Configure PostgreSQL
// optivem-sample:begin
var pgHost = Environment.GetEnvironmentVariable("POSTGRES_DB_HOST") ?? "localhost";
var pgPort = Environment.GetEnvironmentVariable("POSTGRES_DB_PORT") ?? "5432";
var pgName = Environment.GetEnvironmentVariable("POSTGRES_DB_NAME") ?? "app";
var pgUser = Environment.GetEnvironmentVariable("POSTGRES_DB_USER") ?? "app";
var pgPass = Environment.GetEnvironmentVariable("POSTGRES_DB_PASSWORD") ?? "app";
// Pool capped at 10, the default of HikariCP (Java) and node-postgres/TypeORM (TypeScript): every stack shares
// one Neon compute (max_connections 112), and Npgsql's default of 100 per instance exhausted it in the cloud
// acceptance stage (Postgres 53300 -> HTTP 500).
var connectionString = $"Host={pgHost};Port={pgPort};Database={pgName};Username={pgUser};Password={pgPass};Maximum Pool Size=10";
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseNpgsql(connectionString));
// optivem-sample:end

// optivem-sample:begin
// Register services
// Typed HttpClient for JSONPlaceholder with a plain request timeout, so a slow dependency cannot hang a request.
builder.Services.AddHttpClient<IJsonPlaceholderClient, JsonPlaceholderClient>(client => client.Timeout = TimeSpan.FromSeconds(5));
builder.Services.AddScoped<GreetingService>();
// optivem-sample:end

// Register exception handler
builder.Services.AddExceptionHandler<GlobalExceptionHandler>();
builder.Services.AddProblemDetails();

var app = builder.Build();

// Configure the HTTP request pipeline.
app.UseExceptionHandler();

if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error");
}

app.UseStaticFiles();

app.UseRouting();

app.MapRazorPages();
app.MapControllers();

await app.RunAsync();

public partial class Program { }
