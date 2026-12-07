namespace Driver.Port.External.JsonPlaceholder.Dtos;

public class JsonPlaceholderErrorResponse
{
    public string? Message { get; set; }

    public override string ToString()
    {
        return Message ?? string.Empty;
    }
}
