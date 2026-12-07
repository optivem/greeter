using System.Runtime.CompilerServices;
using Common.Domain;
using Dsl.Port.Then.Steps;
using Dsl.Core.Shared;
using Dsl.Core.UseCase.UseCases;

namespace Dsl.Core.Scenario.Then;

public class ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> : IThenOrderHistory
    where TSuccessVerification : ResponseVerification<TSuccessResponse>
{
    private readonly ThenStage<TSuccessResponse, TSuccessVerification> _thenClause;

    private readonly List<Action<BrowseOrderHistoryVerification>> _verifications = [];

    internal ThenSuccessOrderHistory(ThenStage<TSuccessResponse, TSuccessVerification> thenClause)
    {
        _thenClause = thenClause;
    }

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> ContainsOrder(string orderNumber)
    {
        _verifications.Add(v => v.ContainsOrder(orderNumber));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.ContainsOrder(string orderNumber) => ContainsOrder(orderNumber);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> DoesNotContainOrder(string orderNumber)
    {
        _verifications.Add(v => v.DoesNotContainOrder(orderNumber));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.DoesNotContainOrder(string orderNumber) => DoesNotContainOrder(orderNumber);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> IsEmpty()
    {
        _verifications.Add(v => v.IsEmpty());
        return this;
    }

    IThenOrderHistory IThenOrderHistory.IsEmpty() => IsEmpty();

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> HasTotalElements(int expectedTotalElements)
    {
        _verifications.Add(v => v.TotalElements(expectedTotalElements));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.HasTotalElements(int expectedTotalElements) => HasTotalElements(expectedTotalElements);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> ShowsOrders(params string[] orderNumbers)
    {
        _verifications.Add(v => v.OrdersInOrder(orderNumbers.ToList()));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.ShowsOrders(params string[] orderNumbers) => ShowsOrders(orderNumbers);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> ShowsOrderSummary(string orderNumber,
        string expectedOrderTimestamp, string skuAlias, int expectedQuantity, string expectedTotalPrice,
        OrderStatus expectedStatus)
    {
        _verifications.Add(v => v.ShowsOrderSummary(orderNumber, expectedOrderTimestamp, skuAlias, expectedQuantity,
            expectedTotalPrice, expectedStatus));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.ShowsOrderSummary(string orderNumber, string expectedOrderTimestamp,
        string skuAlias, int expectedQuantity, string expectedTotalPrice, OrderStatus expectedStatus)
        => ShowsOrderSummary(orderNumber, expectedOrderTimestamp, skuAlias, expectedQuantity, expectedTotalPrice,
            expectedStatus);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> HasPage(int expectedPage)
    {
        _verifications.Add(v => v.Page(expectedPage));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.HasPage(int expectedPage) => HasPage(expectedPage);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> HasPageSize(int expectedPageSize)
    {
        _verifications.Add(v => v.PageSize(expectedPageSize));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.HasPageSize(int expectedPageSize) => HasPageSize(expectedPageSize);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> ShowsOrder(string orderNumber,
        string skuAlias, int expectedQuantity, OrderStatus expectedStatus)
    {
        _verifications.Add(v => v.ShowsOrder(orderNumber, skuAlias, expectedQuantity, expectedStatus));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.ShowsOrder(string orderNumber, string skuAlias,
        int expectedQuantity, OrderStatus expectedStatus)
        => ShowsOrder(orderNumber, skuAlias, expectedQuantity, expectedStatus);

    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> LinksOrderToItsDetails(string orderNumber)
    {
        _verifications.Add(v => v.LinksOrderToItsDetails(orderNumber));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.LinksOrderToItsDetails(string orderNumber) => LinksOrderToItsDetails(orderNumber);


    public ThenSuccessOrderHistory<TSuccessResponse, TSuccessVerification> ShowsMessage(string expectedMessage)
    {
        _verifications.Add(v => v.Message(expectedMessage));
        return this;
    }

    IThenOrderHistory IThenOrderHistory.ShowsMessage(string expectedMessage) => ShowsMessage(expectedMessage);

    public TaskAwaiter GetAwaiter() => Execute().GetAwaiter();

    private async Task Execute()
    {
        var result = await _thenClause.GetExecutionResult();
        if (result.Result.ShouldSucceed() is not BrowseOrderHistoryVerification verification)
            throw new InvalidOperationException("Cannot verify order history: the executed operation did not browse the order history");

        foreach (var v in _verifications)
        {
            v(verification);
        }
    }
}
