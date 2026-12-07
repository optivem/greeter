namespace Driver.Adapter.External.JsonPlaceholder.Client.Dtos.Error;

public class ExtJsonPlaceholderErrorResponse
{
    public string? Message { get; set; }

    public static ExtJsonPlaceholderErrorResponse From(string message)
    {
        return new ExtJsonPlaceholderErrorResponse { Message = message };
    }

    public override string ToString()
    {
        return Message ?? string.Empty;
    }
}
