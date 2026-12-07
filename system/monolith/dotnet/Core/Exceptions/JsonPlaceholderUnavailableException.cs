namespace MyCompany.MyGreeter.Monolith.Core.Exceptions;

/// <summary>
/// JSONPlaceholder could not answer: it is unreachable, timed out, or returned an error status.
/// A user it reports as missing (404) is not this; that is <see cref="UnknownUserException"/>.
/// </summary>
public class JsonPlaceholderUnavailableException : System.Exception
{
    public JsonPlaceholderUnavailableException(string message) : base(message)
    {
    }

    public JsonPlaceholderUnavailableException(string message, System.Exception innerException) : base(message, innerException)
    {
    }
}
