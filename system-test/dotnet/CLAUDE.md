# .NET-specific instructions

_Shared instructions (ATDD rules, architecture, git safety) are in the `eshop-tests` repository, loaded automatically via the workspace._

## Test Location

- **Acceptance tests** go in `SystemTests/Latest/AcceptanceTests/`
- **Contract tests** go in `SystemTests/Latest/ExternalSystemContractTests/<System>/` (e.g. `JsonPlaceholder/`)
- Do **NOT** add new tests to `Legacy/` — that folder is read-only course reference material.

## Test Pattern

Acceptance tests use the ScenarioDSL pattern — **not** raw driver calls.

<!-- optivem-sample:begin -->
```csharp
public class GreetUserPositiveTest : BaseAcceptanceTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldGreetUserByTheNameJsonPlaceholderHas(Channel channel)
    {
        await Scenario(channel)
            .Given().User().WithId("2").WithName("Ervin Howell")
            .When().Greet().WithUserId("2")
            .Then().ShouldSucceed()
            .And().Greeting()
            .HasMessage("Hello, Ervin Howell!");
    }
}
```
<!-- optivem-sample:end -->

Key rules:
- Extend `BaseAcceptanceTest` (in `Latest/AcceptanceTests/Base/`)
- Use `[Theory]` + `[ChannelData(ChannelType.UI, ChannelType.API)]` with a `Channel channel` parameter — **no separate API/UI subclasses**
- Use `await Scenario(channel).Given()...When()...Then()` DSL — not raw drivers
- File names: `<UseCase>PositiveTest.cs` and `<UseCase>NegativeTest.cs` (one file each)
- Contract tests extend `BaseExternalSystemContractTest` (in `Latest/ExternalSystemContractTests/Base/`)
