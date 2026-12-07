using Common.Domain;
using SystemTests.Latest.AcceptanceTests.Base;
using Dsl.Core.UseCase;
using Optivem.Testing;
using static Dsl.Core.Scenario.ScenarioDefaults;

namespace SystemTests.Latest.AcceptanceTests;

public class BrowseOrderHistoryPositiveTest : BaseAcceptanceTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    [Trait("tag", "UC-002.1")]
    [Trait("tag", "UC-002.2")]
    [Trait("tag", "UC-011.5")]
    public async Task CustomerShouldSeeOwnOrderInHistory(Channel channel)
    {
        await Scenario(channel)
            .Given().Order()
            .When().BrowseOrderHistory()
            .Then().ShouldSucceed()
            .OrderHistory().ContainsOrder(DefaultOrderNumber);
    }

    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    [Trait("tag", "UC-011.1")]
    public async Task AdminShouldSeeCustomerOrderInHistory(Channel channel)
    {
        await Scenario(channel)
            .Given().Order()
            .When().BrowseOrderHistory()
            .Then().ShouldSucceed()
            .OrderHistory().ContainsOrder(DefaultOrderNumber);
    }

    [Theory]
    [ChannelData(ChannelType.API)]
    [Trait("tag", "UC-002.3")]
    public async Task FirstPageShouldReportTheTotalNumberOfMatchingOrders(Channel channel)
    {
        await Scenario(channel)
            .Given().Order()
            .When().BrowseOrderHistory().WithPage("1").WithSize("1")
            .Then().ShouldSucceed()
            .OrderHistory().ContainsOrder(DefaultOrderNumber).HasTotalElements(1);
    }

    [Theory]
    [ChannelData(ChannelType.API)]
    [Trait("tag", "UC-002.3")]
    public async Task PagePastTheLastShouldBeEmpty(Channel channel)
    {
        await Scenario(channel)
            .Given().Order()
            .When().BrowseOrderHistory().WithPage("2")
            .Then().ShouldSucceed()
            .OrderHistory().IsEmpty();
    }

    [Theory]
    [ChannelData(ChannelType.API)]
    [Trait("tag", "UC-002.3")]
    public async Task ShouldShowTheFirstPageOf50OrdersByDefault(Channel channel)
    {
        await Scenario(channel)
            .Given()
            .When().BrowseOrderHistory().WithNoOrderNumberFilter()
            .Then().ShouldSucceed()
            .OrderHistory().HasPage(1).HasPageSize(50);
    }

    // Opening the linked order is ViewOrderPositiveTest's CustomerShouldBeAbleToViewOwnOrder.
    [Theory]
    [ChannelData(ChannelType.UI)]
    [Trait("tag", "UC-002.1")]
    public async Task ShouldLinkEachOfTheCustomersOrdersToItsDetails(Channel channel)
    {
        await Scenario(channel)
            .Given().Order()
            .When().BrowseOrderHistory()
            .Then().ShouldSucceed()
            .OrderHistory().LinksOrderToItsDetails(DefaultOrderNumber);
    }
}
