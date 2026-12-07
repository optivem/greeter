using Dsl.Core.Scenario.Given;
using Dsl.Core.Scenario.When.Steps.Base;
using Driver.Port;
using Dsl.Port;
using Dsl.Port.When.Steps;
using Driver.Adapter;
using Driver.Port.Dtos;
using Dsl.Core.UseCase.UseCases;
using static Dsl.Core.Scenario.ScenarioDefaults;

namespace Dsl.Core.Scenario.When.Steps;

public class WhenBrowseOrderHistory : BaseWhen<BrowseOrderHistoryResponse, BrowseOrderHistoryVerification>, IWhenBrowseOrderHistory
{
    private string? _orderNumber;
    private bool _orderNumberPartOnly;
    private string? _page;
    private string? _size;
    private bool _resetFiltersAfterwards;
    public WhenBrowseOrderHistory(UseCaseDsl app, ScenarioDsl scenario, Func<Task> ensureGiven)
        : base(app, scenario, ensureGiven)
    {
        WithOrderNumber(DefaultOrderNumber);
    }

    public WhenBrowseOrderHistory WithOrderNumber(string? orderNumber)
    {
        _orderNumber = orderNumber;
        _orderNumberPartOnly = false;
        return this;
    }

    public WhenBrowseOrderHistory WithOrderNumberPartOf(string orderNumber)
    {
        _orderNumber = orderNumber;
        _orderNumberPartOnly = true;
        return this;
    }

    IWhenBrowseOrderHistory IWhenBrowseOrderHistory.WithOrderNumberPartOf(string orderNumber) => WithOrderNumberPartOf(orderNumber);

    IWhenBrowseOrderHistory IWhenBrowseOrderHistory.WithOrderNumber(string? orderNumber) => WithOrderNumber(orderNumber);

    public WhenBrowseOrderHistory WithNoOrderNumberFilter() => WithOrderNumber(null);

    IWhenBrowseOrderHistory IWhenBrowseOrderHistory.WithNoOrderNumberFilter() => WithNoOrderNumberFilter();

    public WhenBrowseOrderHistory WithFiltersResetAfterwards()
    {
        _resetFiltersAfterwards = true;
        return this;
    }

    IWhenBrowseOrderHistory IWhenBrowseOrderHistory.WithFiltersResetAfterwards() => WithFiltersResetAfterwards();

    public WhenBrowseOrderHistory WithPage(string? page)
    {
        _page = page;
        return this;
    }

    IWhenBrowseOrderHistory IWhenBrowseOrderHistory.WithPage(string? page) => WithPage(page);

    public WhenBrowseOrderHistory WithSize(string? size)
    {
        _size = size;
        return this;
    }

    IWhenBrowseOrderHistory IWhenBrowseOrderHistory.WithSize(string? size) => WithSize(size);

    protected override async Task<ExecutionResult<BrowseOrderHistoryResponse, BrowseOrderHistoryVerification>> Execute(UseCaseDsl app)
    {
        var shop = await app.MyGreeter(ChannelMode.Dynamic, Channel);
        var browseOrderHistory = shop.BrowseOrderHistory()
            .OrderNumber(_orderNumber)
            .Page(_page)
            .Size(_size);
        if (_orderNumberPartOnly)
        {
            browseOrderHistory.OrderNumberPartOf(_orderNumber!);
        }
        if (_resetFiltersAfterwards)
        {
            browseOrderHistory.ResetFiltersAfterwards();
        }
        var result = await browseOrderHistory.Execute();

        return new ExecutionResultBuilder<BrowseOrderHistoryResponse, BrowseOrderHistoryVerification>(result)
            .OrderNumber(_orderNumber)
            .Build();
    }
}
