using System.Text.Json;
using Microsoft.Extensions.Logging.Abstractions;
using Microsoft.Extensions.Logging.Console;

namespace MyCompany.MyGreeter.Monolith.Api.Observability;

public static class LoggingExtensions
{
    /// <summary>
    /// Structured JSON logs to stdout.
    /// </summary>
    public static WebApplicationBuilder AddMyGreeterLogging(this WebApplicationBuilder builder)
    {
        builder.Logging.AddConsole(options => options.FormatterName = JsonConsoleFormatter.FormatterName);
        builder.Logging.AddConsoleFormatter<JsonConsoleFormatter, ConsoleFormatterOptions>();
        return builder;
    }
}

/// <summary>
/// One JSON object per line: timestamp, level, logger, message (and exception when present).
/// </summary>
public sealed class JsonConsoleFormatter : ConsoleFormatter
{
    public const string FormatterName = "json";

    public JsonConsoleFormatter() : base(FormatterName)
    {
    }

    public override void Write<TState>(in LogEntry<TState> logEntry, IExternalScopeProvider? scopeProvider, TextWriter textWriter)
    {
        var message = logEntry.Formatter(logEntry.State, logEntry.Exception);
        if (message == null && logEntry.Exception == null)
        {
            return;
        }

        using var stream = new MemoryStream();
        using (var writer = new Utf8JsonWriter(stream))
        {
            writer.WriteStartObject();
            writer.WriteString("timestamp", DateTimeOffset.UtcNow.ToString("O"));
            writer.WriteString("level", logEntry.LogLevel.ToString());
            writer.WriteString("logger", logEntry.Category);
            writer.WriteString("message", message);

            if (logEntry.Exception != null)
            {
                writer.WriteString("exception", logEntry.Exception.ToString());
            }

            writer.WriteEndObject();
        }

        textWriter.Write(System.Text.Encoding.UTF8.GetString(stream.GetBuffer(), 0, (int)stream.Length));
        textWriter.Write(Environment.NewLine);
    }
}
