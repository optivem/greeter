using Dsl.Port.Given.Steps.Base;

namespace Dsl.Port.Given.Steps;

/// <summary>A user JSONPlaceholder has (or, when told so, does not have).</summary>
public interface IGivenUser : IGivenStep
{
    IGivenUser WithId(string userId);

    IGivenUser WithName(string name);

    /// <summary>JSONPlaceholder answers 404 for this user id.</summary>
    IGivenUser ThatDoesNotExist();
}
