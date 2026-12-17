using Dsl.Port.Given.Steps.Base;

namespace Dsl.Port.Given.Steps;

/// <summary>JSONPlaceholder's availability, whatever users are staged.</summary>
public interface IGivenJsonPlaceholder : IGivenStep
{
    /// <summary>Every call fails with 503.</summary>
    IGivenJsonPlaceholder Unavailable();
}
