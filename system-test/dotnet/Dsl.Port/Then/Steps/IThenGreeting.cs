using System.Runtime.CompilerServices;

namespace Dsl.Port.Then.Steps;

public interface IThenGreeting
{
    IThenGreeting HasMessage(string expectedMessage);

    IThenUser User(string userId);

    IThenJsonPlaceholder JsonPlaceholder();

    TaskAwaiter GetAwaiter();
}
