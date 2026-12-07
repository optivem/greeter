package com.mycompany.mygreeter.testkit.driver.adapter.api;

import com.mycompany.mygreeter.testkit.driver.adapter.api.client.MyGreeterApiClient;
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCatalogRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCatalogResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCouponsRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCouponsResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseOrderHistoryRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseOrderHistoryResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CancelOrderRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CancelOrderResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.DeliverOrderRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.DeliverOrderResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.PlaceOrderRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.PlaceOrderResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.PublishCouponRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.PublishCouponResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewOrderRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewOrderResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.UpdateProfileRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProfileRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProfileResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProductRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProductResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ManageCartRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ManageCartResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckOutRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckOutResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckAccessibilityRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckAccessibilityResponse;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.common.Result;

public class MyGreeterApiDriver implements MyGreeterDriver {
    private final MyGreeterApiClient apiClient;

    public MyGreeterApiDriver(String baseUrl) {
        this.apiClient = new MyGreeterApiClient(baseUrl);
    }

    @Override
    public void close() {
        Closer.close(apiClient);
    }

    @Override
    public Result<GoToMyGreeterResponse, SystemError> goToMyGreeter(GoToMyGreeterRequest request) {
        return apiClient.health().checkReadiness()
                .mapError(SystemErrorMapper::from)
                .map(value -> GoToMyGreeterResponse.builder().build());
    }

    @Override
    public Result<PlaceOrderResponse, SystemError> placeOrder(PlaceOrderRequest request) {
        return apiClient.orders().placeOrder(request).mapError(SystemErrorMapper::from);
    }

    @Override
    public Result<CancelOrderResponse, SystemError> cancelOrder(CancelOrderRequest request) {
        return apiClient.orders().cancelOrder(request.getOrderNumber())
                .mapError(SystemErrorMapper::from)
                .map(value -> CancelOrderResponse.builder().build());
    }

    @Override
    public Result<DeliverOrderResponse, SystemError> deliverOrder(DeliverOrderRequest request) {
        return apiClient.orders().deliverOrder(request.getOrderNumber())
                .mapError(SystemErrorMapper::from)
                .map(value -> DeliverOrderResponse.builder().build());
    }

    @Override
    public Result<ViewOrderResponse, SystemError> viewOrder(ViewOrderRequest request) {
        return apiClient.orders().viewOrder(request.getOrderNumber()).mapError(SystemErrorMapper::from);
    }

    @Override
    public Result<BrowseOrderHistoryResponse, SystemError> browseOrderHistory(BrowseOrderHistoryRequest request) {
        requireNotSet("followUp", request.getFollowUp());
        return apiClient.orders().browseOrderHistory(request.getOrderNumber(), request.getPage(), request.getSize()).mapError(SystemErrorMapper::from);
    }

    @Override
    public Result<PublishCouponResponse, SystemError> publishCoupon(PublishCouponRequest request) {
        return apiClient.coupons().publishCoupon(request)
                .mapError(SystemErrorMapper::from)
                .map(value -> PublishCouponResponse.builder().build());
    }

    @Override
    public Result<BrowseCouponsResponse, SystemError> browseCoupons(BrowseCouponsRequest request) {
        return apiClient.coupons().browseCoupons(request.getPage(), request.getSize()).mapError(SystemErrorMapper::from);
    }

    @Override
    public Result<ViewProfileResponse, SystemError> viewProfile(ViewProfileRequest request) {
        return apiClient.profile().viewProfile().mapError(SystemErrorMapper::from);
    }

    @Override
    public Result<ViewProfileResponse, SystemError> updateProfile(UpdateProfileRequest request) {
        return apiClient.profile().updateProfile(request).mapError(SystemErrorMapper::from);
    }

    @Override
    public Result<BrowseCatalogResponse, SystemError> browseCatalog(BrowseCatalogRequest request) {
        requireNotSet("headerCategory", request.getHeaderCategory());
        requireNotSet("search", request.getSearch());
        requireNotSet("category", request.getCategory());
        requireNotSet("brands", request.getBrands());
        requireNotSet("sort", request.getSort());
        requireNotSet("followUp", request.getFollowUp());

        return apiClient.products().browseProducts()
                .mapError(SystemErrorMapper::from)
                .map(products -> BrowseCatalogResponse.builder()
                        .products(products)
                        .productCount(products.size())
                        .build());
    }

    @Override
    public Result<ViewProductResponse, SystemError> viewProduct(ViewProductRequest request) {
        requireNotSet("fromCatalog", request.getFromCatalog());
        requireNotSet("cartSku", request.getCartSku());
        requireNotSet("quantity", request.getQuantity());
        requireNotSet("quantityStep", request.getQuantityStep());
        requireNotSet("addToCart", request.getAddToCart());
        requireNotSet("followUp", request.getFollowUp());

        return apiClient.products().viewProduct(request.getSku())
                .mapError(SystemErrorMapper::from)
                .map(product -> ViewProductResponse.builder()
                        .sku(product.getSku())
                        .title(product.getTitle())
                        .brand(product.getBrand())
                        .category(product.getCategory())
                        .description(product.getDescription())
                        .price(product.getPrice())
                        .build());
    }

    /** The cart lives in the browser (session, cookie or local storage): there is no cart API. */
    @Override
    public Result<ManageCartResponse, SystemError> manageCart(ManageCartRequest request) {
        throw new UnsupportedOperationException("The API channel has no cart; run this scenario on the UI channel only");
    }

    @Override
    public Result<CheckOutResponse, SystemError> checkOut(CheckOutRequest request) {
        throw new UnsupportedOperationException("The API channel has no cart to check out; run this scenario on the UI channel only");
    }

    /** The API serves data, not pages: accessibility is a UI-channel check. */
    @Override
    public Result<CheckAccessibilityResponse, SystemError> checkAccessibility(CheckAccessibilityRequest request) {
        throw new UnsupportedOperationException("The API channel has no pages to check for accessibility; run this scenario on the UI channel only");
    }

    /** The API serves the unfiltered catalog; filtering, search and sort happen in the UI. */
    private static void requireNotSet(String input, Object value) {
        if (value != null) {
            throw new UnsupportedOperationException("The API channel cannot send '" + input + "'; run this scenario on the UI channel only");
        }
    }
}
