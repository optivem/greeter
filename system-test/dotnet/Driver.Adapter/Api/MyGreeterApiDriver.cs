using Common;
using Driver.Adapter.Shared.Client.Http;
using Driver.Adapter.Api.Client.Dtos.Errors;
using Driver.Adapter.Api.Client;
using Driver.Port.Dtos;
using Driver.Port.Dtos.Error;
using Driver.Port;

namespace Driver.Adapter.Api;

public class MyGreeterApiDriver : IMyGreeterDriver
{
    private readonly MyGreeterApiClient _apiClient;
    public MyGreeterApiDriver(string baseUrl)
    {
        _apiClient = new MyGreeterApiClient(baseUrl);
    }

    public ValueTask DisposeAsync()
    {
        _apiClient?.Dispose();
        GC.SuppressFinalize(this);
        return ValueTask.CompletedTask;
    }

    public Task<Result<GoToMyGreeterResponse, SystemError>> GoToMyGreeterAsync(GoToMyGreeterRequest request)
        => _apiClient.Health().CheckReadinessAsync()
            .MapErrorAsync(MapError)
            .MapAsync(_ => new GoToMyGreeterResponse());

    private static SystemError MapError(ProblemDetailResponse problemDetail) => SystemErrorMapper.From(problemDetail);

    public Task<Result<PlaceOrderResponse, SystemError>> PlaceOrderAsync(PlaceOrderRequest request)
        => _apiClient.Orders().PlaceOrderAsync(request)
            .MapErrorAsync(MapError);

    public Task<Result<CancelOrderResponse, SystemError>> CancelOrderAsync(CancelOrderRequest request)
        => _apiClient.Orders().CancelOrderAsync(request.OrderNumber)
            .MapErrorAsync(MapError)
            .MapAsync(_ => new CancelOrderResponse());

    public async Task<Result<DeliverOrderResponse, SystemError>> DeliverOrderAsync(DeliverOrderRequest request)
        => await _apiClient.Orders().DeliverOrderAsync(request.OrderNumber)
            .MapErrorAsync(MapError)
            .MapAsync(_ => new DeliverOrderResponse());

    public Task<Result<ViewOrderResponse, SystemError>> ViewOrderAsync(ViewOrderRequest request)
    {
        return _apiClient.Orders().ViewOrderAsync(request.OrderNumber)
            .MapErrorAsync(MapError);
    }

    public Task<Result<BrowseOrderHistoryResponse, SystemError>> BrowseOrderHistoryAsync(BrowseOrderHistoryRequest request)
    {
        RequireNotSet("followUp", request.FollowUp);
        return _apiClient.Orders().BrowseOrderHistoryAsync(request.OrderNumber, request.Page, request.Size)
            .MapErrorAsync(MapError);
    }

    public async Task<Result<PublishCouponResponse, SystemError>> PublishCouponAsync(PublishCouponRequest request)
        => await _apiClient.Coupons().PublishCouponAsync(request)
            .MapErrorAsync(MapError)
            .MapAsync(_ => new PublishCouponResponse());

    public async Task<Result<BrowseCouponsResponse, SystemError>> BrowseCouponsAsync(BrowseCouponsRequest request)
        => await _apiClient.Coupons().BrowseCouponsAsync(request.Page, request.Size)
            .MapErrorAsync(MapError);

    public Task<Result<ViewProfileResponse, SystemError>> ViewProfileAsync(ViewProfileRequest request)
    {
        return _apiClient.Profile().ViewProfileAsync()
            .MapErrorAsync(MapError);
    }

    public Task<Result<ViewProfileResponse, SystemError>> UpdateProfileAsync(UpdateProfileRequest request)
        => _apiClient.Profile().UpdateProfileAsync(request)
            .MapErrorAsync(MapError);

    public Task<Result<BrowseCatalogResponse, SystemError>> BrowseCatalogAsync(BrowseCatalogRequest request)
    {
        RequireNotSet("headerCategory", request.HeaderCategory);
        RequireNotSet("search", request.Search);
        RequireNotSet("category", request.Category);
        RequireNotSet("brands", request.Brands);
        RequireNotSet("sort", request.Sort);
        RequireNotSet("followUp", request.FollowUp);

        return _apiClient.Products().BrowseProductsAsync()
            .MapErrorAsync(MapError)
            .MapAsync(products => new BrowseCatalogResponse { Products = products, ProductCount = products.Count });
    }

    public Task<Result<ViewProductResponse, SystemError>> ViewProductAsync(ViewProductRequest request)
    {
        RequireNotSet("fromCatalog", request.FromCatalog);
        RequireNotSet("cartSku", request.CartSku);
        RequireNotSet("quantity", request.Quantity);
        RequireNotSet("quantityStep", request.QuantityStep);
        RequireNotSet("addToCart", request.AddToCart);
        RequireNotSet("followUp", request.FollowUp);

        return _apiClient.Products().ViewProductAsync(request.Sku!)
            .MapErrorAsync(MapError)
            .MapAsync(product => new ViewProductResponse
            {
                Sku = product.Sku,
                Title = product.Title,
                Brand = product.Brand,
                Category = product.Category,
                Description = product.Description,
                Price = product.Price,
            });
    }

    /// <summary>The cart lives in the browser (session, cookie or local storage): there is no cart API.</summary>
    public Task<Result<ManageCartResponse, SystemError>> ManageCartAsync(ManageCartRequest request)
        => throw new NotSupportedException("The API channel has no cart; run this scenario on the UI channel only");

    public Task<Result<CheckOutResponse, SystemError>> CheckOutAsync(CheckOutRequest request)
        => throw new NotSupportedException("The API channel has no cart to check out; run this scenario on the UI channel only");

    /// <summary>The API serves data, not pages: accessibility is a UI-channel check.</summary>
    public Task<Result<CheckAccessibilityResponse, SystemError>> CheckAccessibilityAsync(CheckAccessibilityRequest request)
        => throw new NotSupportedException("The API channel has no pages to check for accessibility; run this scenario on the UI channel only");

    /// <summary>The API serves the unfiltered catalog; filtering, search and sort happen in the UI.</summary>
    private static void RequireNotSet(string input, object? value)
    {
        if (value != null)
        {
            throw new NotSupportedException($"The API channel cannot send '{input}'; run this scenario on the UI channel only");
        }
    }
}
