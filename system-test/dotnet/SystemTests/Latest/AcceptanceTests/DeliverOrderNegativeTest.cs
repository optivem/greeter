using SystemTests.Latest.AcceptanceTests.Base;
using Dsl.Core.UseCase;
using Common.Domain;
using Optivem.Testing;
using static SystemTests.Commons.Constants.ErrorMessages;

namespace SystemTests.Latest.AcceptanceTests;

public class DeliverOrderNegativeTest : BaseAcceptanceTest
{

    [Theory]
    [ChannelData(ChannelType.API)]
    [Trait("tag", "UC-012.5")]
    public async Task ShouldNotDeliverNonExistentOrder(Channel channel)
    {
        await Scenario(channel)
            .Given()
            .When().DeliverOrder().WithOrderNumber("NON-EXISTENT-ORDER-99999")
            .Then().ShouldFail()
            .ErrorMessage("Order NON-EXISTENT-ORDER-99999 does not exist.");
    }

    [Theory]
    [ChannelData(ChannelType.API)]
    [ChannelInlineData(OrderStatus.Cancelled)]
    [ChannelInlineData(OrderStatus.Delivered)]
    [Trait("tag", "UC-012.6")]
    public async Task ShouldNotDeliverOrderThatIsNotPlaced(Channel channel, OrderStatus status)
    {
        await Scenario(channel)
            .Given().Order().WithStatus(status)
            .When().DeliverOrder()
            .Then().ShouldFail()
            .ErrorMessage("Order cannot be delivered in its current status")
            .And().Order()
            .HasStatus(status);
    }

    [Theory]
    [ChannelData(ChannelType.UI)]
    [Trait("tag", "UC-012.2")]
    public async Task ShouldOfferNeitherDeliverNorCancelOnceTheOrderIsDelivered(Channel channel)
    {
        await Scenario(channel)
            .Given().Order().WithStatus(OrderStatus.Delivered)
            .When().ViewOrder()
            .Then().ShouldSucceed()
            .And().Order()
            .DoesNotOfferDeliverOrder()
            .DoesNotOfferCancelOrder();
    }

    [Theory]
    [ChannelData(ChannelType.UI)]
    [Trait("tag", "UC-012.3")]
    public async Task CustomerShouldNotBeOfferedDeliverOrder(Channel channel)
    {
        await Scenario(channel)
            .Given().Order()
            .When().ViewOrder()
            .Then().ShouldSucceed()
            .And().Order()
            .DoesNotOfferDeliverOrder();
    }
}
