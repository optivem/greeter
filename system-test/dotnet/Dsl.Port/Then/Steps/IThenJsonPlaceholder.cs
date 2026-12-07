using System.Runtime.CompilerServices;

namespace Dsl.Port.Then.Steps;

public interface IThenJsonPlaceholder
{
    /// <summary>Every JSONPlaceholder call fails: asking it for a user gets an error instead of the user.</summary>
    IThenJsonPlaceholder IsUnavailable();

    /// <summary>JSONPlaceholder has no user with this id: asking for it gets an error instead of a user.</summary>
    IThenJsonPlaceholder HasNoUser(string userId);

    IThenUser User(string userId);

    TaskAwaiter GetAwaiter();
}
