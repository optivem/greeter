namespace MyCompany.MyGreeter.Monolith.Core.Dtos.External;

/// <summary>The part of JSONPlaceholder's user the greeting needs; the real one carries an address, a company and more.</summary>
public record JsonPlaceholderUserResponse(long Id, string? Name);
