using Dsl.Port.Then.Steps;

namespace Dsl.Port.Then;

public interface IThenStage
{
    IThenJsonPlaceholder JsonPlaceholder();

    IThenUser User(string userId);
}
