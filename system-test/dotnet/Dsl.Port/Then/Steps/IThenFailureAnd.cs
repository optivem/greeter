namespace Dsl.Port.Then.Steps;

public interface IThenFailureAnd
{
    IThenUser User(string userId);

    IThenJsonPlaceholder JsonPlaceholder();
}
