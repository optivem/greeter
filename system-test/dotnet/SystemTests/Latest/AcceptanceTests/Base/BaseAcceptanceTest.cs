using Dsl.Port;
using Dsl.Core.Shared;
using SystemTests.Latest.Base;
using SystemTests.TestInfrastructure.Configuration;

namespace SystemTests.Latest.AcceptanceTests.Base;

public abstract class BaseAcceptanceTest : BaseScenarioDslTest
{
    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
    }

    protected override ExternalSystemMode? GetFixedExternalSystemMode()
    {
        return ExternalSystemMode.Stub;
    }
}
