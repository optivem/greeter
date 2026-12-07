namespace MyCompany.MyGreeter.Backend.Core.Exceptions;

/// <summary>JSONPlaceholder has no user with the id the caller asked to greet.</summary>
public class UnknownUserException : System.Exception
{
    public UnknownUserException(string userId) : base($"User with id {userId} does not exist")
    {
    }
}
