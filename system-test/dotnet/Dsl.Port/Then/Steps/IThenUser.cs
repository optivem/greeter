using System.Runtime.CompilerServices;

namespace Dsl.Port.Then.Steps;

public interface IThenUser
{
    IThenUser HasUserId(string expectedUserId);

    IThenUser HasName(string expectedName);

    IThenUser User(string userId);

    IThenJsonPlaceholder JsonPlaceholder();

    TaskAwaiter GetAwaiter();
}
