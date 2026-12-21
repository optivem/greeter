namespace Dsl.Port.Then.Steps;

public interface IThenSuccessAnd
{
    // optivem-sample:begin
    /// <summary>The greeting the executed operation answered with.</summary>
    IThenGreeting Greeting();
    // optivem-sample:end


    IThenUser User(string userId);

    IThenJsonPlaceholder JsonPlaceholder();
}
