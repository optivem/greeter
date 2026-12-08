using Microsoft.EntityFrameworkCore;
using MyCompany.MyGreeter.Monolith.Api;
using MyCompany.MyGreeter.Monolith.Api.OpenApi;
using MyCompany.MyGreeter.Monolith.Api.Exception;
using MyCompany.MyGreeter.Monolith.Api.Observability;
using MyCompany.MyGreeter.Monolith.Api.Resilience;
using MyCompany.MyGreeter.Monolith.Api.Security;
using MyCompany.MyGreeter.Monolith.Core.Services;
using MyCompany.MyGreeter.Monolith.Core.Services.External;
using MyCompany.MyGreeter.Monolith.Data;

var builder = WebApplication.CreateBuilder(args);
// No "Server: Kestrel" header: it only tells a scanner what to aim at.
builder.WebHost.ConfigureKestrel(options => options.AddServerHeader = false);

// With APP_PROFILE=prod (production deploy only), refuse to start on missing or test-default secrets.
ProductionConfigGuard.EnsureSafeForProduction(builder.Configuration);

// Structured JSON logs with trace IDs (always on); OpenTelemetry export only when OTEL_EXPORTER_OTLP_ENDPOINT is set.
builder.AddMyGreeterObservability();

// Add services to the container.
builder.Services.AddRazorPages(options => options.Conventions.AddPageRoute("/Index", "greetings"));
builder.Services.AddControllers(options =>
{
    options.Filters.Add<ValidationProblemFilter>();
});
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

// Register services
// Typed HttpClients for the external systems, each behind timeout + retry + circuit breaker.
builder.Services.AddMyGreeterExternalSystemClients(builder.Configuration);
builder.Services.AddScoped<GreetingService>();

// Register exception handler
builder.Services.AddExceptionHandler<GlobalExceptionHandler>();
builder.Services.AddProblemDetails();
// Code-first OpenAPI at /v3/api-docs, Swagger UI at /swagger-ui (parity with the Java backends' springdoc).
builder.Services.AddMyGreeterOpenApi();
// Public /livez and /readyz probes (the Docker HEALTHCHECK uses /livez).
builder.Services.AddMyGreeterHealthProbes();

var app = builder.Build();

// Configure the HTTP request pipeline.
app.UseMyGreeterSecurityHeaders();

app.Use(async (context, next) =>
{
    context.Request.EnableBuffering();
    await next();
});

app.UseExceptionHandler();

if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error");
}

app.UseStaticFiles();

app.UseRouting();

app.MapRazorPages();
app.MapControllers();
app.MapMyGreeterOpenApi();
app.MapMyGreeterHealthProbes();

await app.RunAsync();

public partial class Program { }
