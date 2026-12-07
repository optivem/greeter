namespace Dsl.Port.Then.Steps;

public interface IThenSuccessAnd
{
    /// <summary>The greeting the executed operation answered with.</summary>
    IThenGreeting Greeting();

    IThenUser User(string userId);

    IThenJsonPlaceholder JsonPlaceholder();
}
