using Microsoft.Extensions.Configuration;
using MyCompany.MyGreeter.Backend.Api;
using Xunit;

namespace MyCompany.MyGreeter.Backend.Tests.Unit;

public class ProductionConfigGuardTest
{
    private static IConfiguration Config(params (string Key, string Value)[] values) =>
        new ConfigurationBuilder()
            .AddInMemoryCollection(values.Select(v => new KeyValuePair<string, string?>(v.Key, v.Value)))
            .Build();

    [Fact]
    public void AcceptsRealValues()
    {
        Assert.Empty(ProductionConfigGuard.Problems(Config(("POSTGRES_DB_PASSWORD", "s3cret"))));
    }

    [Fact]
    public void RejectsTestDefaults()
    {
        Assert.Equal(["POSTGRES_DB_PASSWORD is missing or the test default"],
            ProductionConfigGuard.Problems(Config(("POSTGRES_DB_PASSWORD", "app"))));
    }

    [Fact]
    public void RejectsMissingValues()
    {
        Assert.Single(ProductionConfigGuard.Problems(Config()));
    }
}
