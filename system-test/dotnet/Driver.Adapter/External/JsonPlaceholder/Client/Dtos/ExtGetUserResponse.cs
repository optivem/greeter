namespace Driver.Adapter.External.JsonPlaceholder.Client.Dtos;

/// <summary>The part of JSONPlaceholder's user the greeting needs; the real one carries an address, a company and more.</summary>
public class ExtGetUserResponse
{
    public long? Id { get; set; }
    public string? Name { get; set; }
}
