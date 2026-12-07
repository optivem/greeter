package com.mycompany.mygreeter.testkit.driver.adapter.ui;

import com.microsoft.playwright.Browser;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.MyGreeterUiClient;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CartPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CatalogPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CheckoutConfirmationPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CheckoutPage;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckOutRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckOutResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckAccessibilityRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckAccessibilityResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CouponManagementPage;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCatalogRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCatalogResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.HomePage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.NewOrderPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.OrderDetailsPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.OrderHistoryPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.ProductPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.ProfilePage;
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
import com.mycompany.mygreeter.testkit.driver.port.dtos.ManageCartRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ManageCartResponse;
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
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;
import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.common.domain.OrderStatus;

import java.util.Arrays;
import java.util.List;

import static com.mycompany.mygreeter.testkit.dsl.core.usecase.commons.SystemResults.failure;
import static com.mycompany.mygreeter.testkit.dsl.core.usecase.commons.SystemResults.success;

public class MyGreeterUiDriver implements MyGreeterDriver {
    private final MyGreeterUiClient client;

    private Page currentPage = Page.NONE;
    private HomePage homePage;
    private NewOrderPage newOrderPage;
    private OrderHistoryPage orderHistoryPage;
    private OrderDetailsPage orderDetailsPage;
    private CouponManagementPage couponManagementPage;

    public MyGreeterUiDriver(String baseUrl, Browser browser) {
        this.client = new MyGreeterUiClient(baseUrl, browser);
    }

    @Override
    public void close() {
        client.close();
    }

    @Override
    public Result<GoToMyGreeterResponse, SystemError> goToMyGreeter(GoToMyGreeterRequest request) {
        homePage = client.openHomePage();

        if (!client.isStatusOk() || !client.isPageLoaded()) {
            return failure("Failed to load home page");
        }

        currentPage = Page.HOME;
        return success(GoToMyGreeterResponse.builder().build());
    }

    @Override
    public Result<PlaceOrderResponse, SystemError> placeOrder(PlaceOrderRequest request) {
        requireNotSet("Idempotency-Key", request.getIdempotencyKey());
        requireNotSet("shippingAddress", request.getShippingAddress());
        var sku = request.getSku();
        var quantity = request.getQuantity();
        var country = request.getCountry();
        var couponCode = request.getCouponCode();

        var pageResult = ensureOnNewOrderPage();
        if (pageResult.isFailure()) {
            return failure(pageResult.getError());
        }

        newOrderPage.inputSku(sku);
        newOrderPage.inputQuantity(quantity);
        // No country: the customer leaves the one Quick order prefilled from the saved profile (UC-010 BR-5).
        if (country != null) {
            newOrderPage.inputCountry(country);
        }
        if (couponCode != null && !couponCode.isBlank()) {
            newOrderPage.inputCouponCode(couponCode);
        }
        newOrderPage.clickPlaceOrder();

        var result = newOrderPage.getResult();

        if (result.isFailure()) {
            return failure(result.getError());
        }

        var orderNumberValue = NewOrderPage.getOrderNumber(result.getValue());

        var response = PlaceOrderResponse.builder().orderNumber(orderNumberValue).build();
        return Result.success(response);
    }

    @Override
    public Result<CancelOrderResponse, SystemError> cancelOrder(CancelOrderRequest request) {
        var viewResult = viewOrder(ViewOrderRequest.builder().orderNumber(request.getOrderNumber()).build());

        if (viewResult.isFailure()) {
            return failure(viewResult.getError());
        }

        orderDetailsPage.clickCancelOrder();

        var result = orderDetailsPage.getResult();

        if (result.isFailure()) {
            return failure(result.getError());
        }

        return success(CancelOrderResponse.builder().build());
    }

    @Override
    public Result<DeliverOrderResponse, SystemError> deliverOrder(DeliverOrderRequest request) {
        var viewResult = readOrderDetails(request.getOrderNumber());

        if (viewResult.isFailure()) {
            return failure(viewResult.getError());
        }

        orderDetailsPage.clickDeliverOrder();

        var result = orderDetailsPage.getResult();

        if (result.isFailure()) {
            return failure(result.getError());
        }

        return success(DeliverOrderResponse.builder().build());
    }

    @Override
    public Result<ViewOrderResponse, SystemError> viewOrder(ViewOrderRequest request) {
        return readOrderDetails(request.getOrderNumber());
    }

    /** Opens and reads the order details page. */
    private Result<ViewOrderResponse, SystemError> readOrderDetails(String orderNumber) {
        var result = ensureOnOrderDetailsPage(orderNumber);
        if (result.isFailure()) {
            return failure(result.getError());
        }

        return success(readShownOrderDetails());
    }

    /** Reads the order details page that has loaded. */
    private ViewOrderResponse readShownOrderDetails() {
        var displayOrderNumber = orderDetailsPage.getOrderNumber();
        var orderTimestamp = orderDetailsPage.getOrderTimestamp();
        var sku = orderDetailsPage.getSku();
        var quantity = orderDetailsPage.getQuantity();
        var country = orderDetailsPage.getCountry();
        var unitPrice = orderDetailsPage.getUnitPrice();
        var basePrice = orderDetailsPage.getBasePrice();
        var discountRate = orderDetailsPage.getDiscountRate();
        var discountAmount = orderDetailsPage.getDiscountAmount();
        var subtotalPrice = orderDetailsPage.getSubtotalPrice();
        var taxRate = orderDetailsPage.getTaxRate();
        var taxAmount = orderDetailsPage.getTaxAmount();
        var totalPrice = orderDetailsPage.getTotalPrice();
        var status = orderDetailsPage.getStatus();
        var appliedCoupon = orderDetailsPage.getAppliedCoupon();

        var response = ViewOrderResponse.builder()
                .orderNumber(displayOrderNumber)
                .orderTimestamp(orderTimestamp)
                .sku(sku)
                .quantity(quantity)
                .country(country)
                .unitPrice(unitPrice)
                .basePrice(basePrice)
                .discountRate(discountRate)
                .discountAmount(discountAmount)
                .subtotalPrice(subtotalPrice)
                .taxRate(taxRate)
                .taxAmount(taxAmount)
                .totalPrice(totalPrice)
                .status(status)
                .appliedCouponCode(appliedCoupon)
                .cancelOffered(!orderDetailsPage.isCancelButtonHidden())
                .deliverOffered(!orderDetailsPage.isDeliverButtonHidden())
                .build();

        return response;
    }

    @Override
    public Result<BrowseOrderHistoryResponse, SystemError> browseOrderHistory(BrowseOrderHistoryRequest request) {
        requireNotSet("page", request.getPage());
        requireNotSet("size", request.getSize());
        orderHistoryPage = getHomePage().clickOrderHistory();
        currentPage = Page.ORDER_HISTORY;

        var orderNumber = request.getOrderNumber();
        var hasOrderNumber = orderNumber != null && !orderNumber.isBlank();
        if (hasOrderNumber) {
            orderHistoryPage.inputOrderNumber(orderNumber);
            orderHistoryPage.clickSearch();
        }

        if (BrowseOrderHistoryRequest.RESET_FILTERS.equals(request.getFollowUp())) {
            orderHistoryPage.readOrderNumbers();
            orderHistoryPage.inputOrderNumber("");
            orderHistoryPage.clickSearch();
        } else if (request.getFollowUp() != null) {
            throw new IllegalArgumentException("Unknown order history follow-up: " + request.getFollowUp());
        }

        var response = BrowseOrderHistoryResponse.builder()
                .orders(orderHistoryPage.readOrders())
                .message(orderHistoryPage.readMessage())
                .build();
        return success(response);
    }

    @Override
    public Result<PublishCouponResponse, SystemError> publishCoupon(PublishCouponRequest request) {
        var pageResult = ensureOnCouponManagementPage();
        if (pageResult.isFailure()) {
            return failure(pageResult.getError());
        }

        couponManagementPage.inputCouponCode(request.getCode());
        couponManagementPage.inputDiscountRate(request.getDiscountRate());
        couponManagementPage.inputValidFrom(request.getValidFrom());
        couponManagementPage.inputValidTo(request.getValidTo());
        couponManagementPage.inputUsageLimit(request.getUsageLimit());
        couponManagementPage.clickPublishCoupon();

        return couponManagementPage.getResult()
                .map(value -> PublishCouponResponse.builder().build());
    }

    @Override
    public Result<BrowseCouponsResponse, SystemError> browseCoupons(BrowseCouponsRequest request) {
        requireNotSet("page", request.getPage());
        requireNotSet("size", request.getSize());
        var pageResult = navigateToCouponManagementPage();
        if (pageResult.isFailure()) {
            return failure(pageResult.getError());
        }

        var coupons = couponManagementPage.readCoupons();

        var response = BrowseCouponsResponse.builder()
                .coupons(coupons)
                .build();

        return success(response);
    }

    @Override
    public Result<ViewProfileResponse, SystemError> viewProfile(ViewProfileRequest request) {
        var profilePage = client.openProfilePage();
        currentPage = Page.NONE;
        return success(profilePage.read());
    }

    @Override
    public Result<ViewProfileResponse, SystemError> updateProfile(UpdateProfileRequest request) {
        var profilePage = client.openProfilePage();
        currentPage = Page.NONE;
        profilePage.input(request);
        profilePage.clickSaveProfile();

        var result = profilePage.getResult();
        if (result.isFailure()) {
            return failure(result.getError());
        }

        var response = profilePage.read();
        response.setMessage(result.getValue().trim());
        return success(response);
    }

    @Override
    public Result<BrowseCatalogResponse, SystemError> browseCatalog(BrowseCatalogRequest request) {
        var catalogPage = client.openCatalogInNewSession();
        resetPages();
        catalogPage.waitForLoaded();

        if (request.getHeaderCategory() != null) {
            catalogPage.clickHeaderCategory(request.getHeaderCategory());
        }
        if (request.getSearch() != null) {
            catalogPage.search(request.getSearch());
        }
        if (request.getCategory() != null) {
            catalogPage.selectCategory(request.getCategory());
        }
        if (request.getBrands() != null) {
            Arrays.stream(request.getBrands().split(BrowseCatalogRequest.BRAND_SEPARATOR))
                    .map(String::trim)
                    .filter(brand -> !brand.isEmpty())
                    .forEach(catalogPage::tickBrand);
        }
        if (request.getSort() != null) {
            catalogPage.sortBy(request.getSort());
        }
        if (BrowseCatalogRequest.REOPEN_PAGE_ADDRESS.equals(request.getFollowUp())) {
            catalogPage.reopenPageAddress();
        } else if (BrowseCatalogRequest.CLEAR_FILTERS.equals(request.getFollowUp())) {
            catalogPage.clickClearFilters();
        } else if (request.getFollowUp() != null) {
            throw new IllegalArgumentException("Unknown catalog follow-up: " + request.getFollowUp());
        }

        return success(catalogPage.read());
    }

    /** The cart line, if any, is added first, from that product's page, in a fresh session. */
    @Override
    public Result<ViewProductResponse, SystemError> viewProduct(ViewProductRequest request) {
        client.startNewSession();
        resetPages();

        if (request.getCartSku() != null) {
            var cartProductPage = client.openProductPage(request.getCartSku());
            cartProductPage.waitForLoaded();
            cartProductPage.inputQuantity(request.getCartQuantity());
            cartProductPage.clickAddToCart();
        }

        ProductPage productPage;
        if (Boolean.TRUE.equals(request.getFromCatalog())) {
            var catalogPage = client.openCatalogInSession();
            catalogPage.waitForLoaded();
            productPage = catalogPage.clickProduct(request.getSku());
        } else {
            productPage = client.openProductPage(request.getSku());
        }
        productPage.waitForLoaded();

        if (request.getQuantity() != null) {
            productPage.inputQuantity(request.getQuantity());
        }
        if (ViewProductRequest.INCREASE.equals(request.getQuantityStep())) {
            productPage.clickIncreaseQuantity();
        } else if (ViewProductRequest.DECREASE.equals(request.getQuantityStep())) {
            productPage.clickDecreaseQuantity();
        } else if (request.getQuantityStep() != null) {
            throw new IllegalArgumentException("Unknown quantity step: " + request.getQuantityStep());
        }
        var addToCart = Boolean.TRUE.equals(request.getAddToCart());
        if (addToCart) {
            productPage.clickAddToCart();
        }

        var response = productPage.read();

        if (ViewProductRequest.BACK_TO_CATALOG.equals(request.getFollowUp())) {
            var catalog = productPage.clickBackToCatalog().read();
            response.setCatalogSkus(catalog.getProducts().stream().map(product -> product.getSku()).toList());
        } else if (request.getFollowUp() != null) {
            throw new IllegalArgumentException("Unknown product follow-up: " + request.getFollowUp());
        }
        if (addToCart) {
            response.setCartLines(client.openCartPage().readLines());
        }

        return success(response);
    }

    /**
     * A new session first gets the cart lines, each from its product page; then the action runs, and the cart is read.
     */
    @Override
    public Result<ManageCartResponse, SystemError> manageCart(ManageCartRequest request) {
        if (!Boolean.TRUE.equals(request.getContinueSession())) {
            var filled = startCartSession(request.getCartLines());
            if (filled.isFailure()) {
                return failure(filled.getError());
            }
        }
        var action = request.getAction();
        if (action == null) {
            return success(ManageCartResponse.builder().build());
        }

        String message = null;
        Integer cartItemCount = null;
        CartPage cartPage = null;
        switch (action) {
            case ManageCartRequest.VIEW_CART -> {
                // The cart is read below.
            }
            case ManageCartRequest.BROWSE_CATALOG, ManageCartRequest.ADD_FROM_CATALOG -> {
                var catalogPage = client.openCatalogInSession();
                catalogPage.waitForLoaded();
                if (ManageCartRequest.ADD_FROM_CATALOG.equals(action)) {
                    message = catalogPage.clickAddToCart(request.getSku());
                }
                cartItemCount = catalogPage.readCartItemCount();
            }
            case ManageCartRequest.ADD_FROM_PRODUCT_PAGE -> {
                var productPage = client.openProductPage(request.getSku());
                productPage.waitForLoaded();
                productPage.inputQuantity(request.getQuantity());
                productPage.clickAddToCart();
                var shown = productPage.read();
                message = shown.getMessage();
                cartItemCount = shown.getCartItemCount();
            }
            case ManageCartRequest.CHANGE_QUANTITY, ManageCartRequest.INCREASE_QUANTITY,
                 ManageCartRequest.DECREASE_QUANTITY, ManageCartRequest.REMOVE_LINE -> {
                cartPage = client.openCartPage();
                cartPage.waitForLoaded();
                switch (action) {
                    case ManageCartRequest.CHANGE_QUANTITY -> cartPage.inputQuantity(request.getSku(), request.getQuantity());
                    case ManageCartRequest.INCREASE_QUANTITY -> cartPage.clickIncreaseQuantity(request.getSku());
                    case ManageCartRequest.DECREASE_QUANTITY -> cartPage.clickDecreaseQuantity(request.getSku());
                    default -> cartPage.clickRemove(request.getSku());
                }
                message = cartPage.readNotification();
            }
            case ManageCartRequest.REVISIT -> {
                client.revisit();
                var catalogPage = client.openCatalogInSession();
                catalogPage.waitForLoaded();
                cartItemCount = client.currentPageInSession().readCartItemCount();
            }
            default -> throw new IllegalArgumentException("Unknown cart action: " + action);
        }

        if (cartPage == null) {
            cartPage = client.openCartPage();
        }
        var response = cartPage.read(message, cartItemCount);
        return success(response);
    }

    /** Checks the page the last step left open, in the same browser session. */
    @Override
    public Result<CheckAccessibilityResponse, SystemError> checkAccessibility(CheckAccessibilityRequest request) {
        return success(CheckAccessibilityResponse.builder().violations(client.accessibilityViolations()).build());
    }

    /**
     * A new session first gets the cart lines, each from its product page; then the checkout is opened, and, when asked, the order placed.
     */
    @Override
    public Result<CheckOutResponse, SystemError> checkOut(CheckOutRequest request) {
        if (!Boolean.TRUE.equals(request.getContinueSession())) {
            var lines = request.getCartLines() == null ? List.<ManageCartRequest.CartLineDto>of() : request.getCartLines().stream()
                    .map(line -> ManageCartRequest.CartLineDto.builder().sku(line.getSku()).quantity(line.getQuantity()).build())
                    .toList();
            var filled = startCartSession(lines);
            if (filled.isFailure()) {
                return failure(filled.getError());
            }
        }

        if (CheckOutRequest.PROCEED_FROM_CART.equals(request.getEntry())) {
            client.proceedToCheckoutFromCart();
        } else if (request.getEntry() == null || CheckOutRequest.OPEN.equals(request.getEntry())) {
            client.openCheckoutPage();
        } else {
            throw new IllegalArgumentException("Unknown checkout entry: " + request.getEntry());
        }

        var pageClient = client.sessionPageClient();
        var checkoutPage = new CheckoutPage(pageClient);
        var response = CheckOutResponse.builder().messageDetails(List.of()).build();
        if (!checkoutPage.isShown()) {
            return success(readWhereTheCheckoutSentTheCustomer(response));
        }

        response.setOpenedTaxCountry(checkoutPage.readTaxCountry());
        response.setOpenedEstimatedTaxRate(checkoutPage.readEstimatedTaxRate());
        if (request.getShippingAddress() != null) {
            checkoutPage.inputShippingAddress(request.getShippingAddress());
        }
        if (Boolean.FALSE.equals(request.getSaveAsDefault())) {
            checkoutPage.setSaveAsDefault(false);
        }
        if (request.getCouponCode() != null) {
            checkoutPage.inputCouponCode(request.getCouponCode());
        }
        if (!Boolean.TRUE.equals(request.getPlaceOrder())) {
            response.setShownPage(CheckOutResponse.CHECKOUT);
            checkoutPage.readInto(response);
            return success(response);
        }

        checkoutPage.clickPlaceOrder();
        var confirmationPage = new CheckoutConfirmationPage(pageClient);
        if (confirmationPage.isShown()) {
            response.setShownPage(CheckOutResponse.CONFIRMATION);
            confirmationPage.readInto(response);
        } else {
            response.setShownPage(CheckOutResponse.CHECKOUT);
            checkoutPage.readInto(response);
            response.setConfirmedOrders(List.of());
        }
        response.setCartLines(client.openCartPage().readLines());
        return success(response);
    }

    /** The checkout was not shown: the app sent the customer to the cart, or to some other page. */
    private CheckOutResponse readWhereTheCheckoutSentTheCustomer(CheckOutResponse response) {
        var path = client.currentPath();
        if (path.endsWith("/cart")) {
            var cart = new CartPage(client.sessionPageClient()).read(null, null);
            response.setShownPage(CheckOutResponse.CART);
            response.setMessage(cart.getMessage());
        } else {
            response.setShownPage(path);
        }
        return response;
    }

    /** A fresh session whose cart gets these lines, in order. */
    private Result<Void, SystemError> startCartSession(List<ManageCartRequest.CartLineDto> cartLines) {
        client.startNewSession();
        resetPages();
        for (var line : cartLines == null ? List.<ManageCartRequest.CartLineDto>of() : cartLines) {
            var productPage = client.openProductPage(line.getSku());
            productPage.waitForLoaded();
            productPage.inputQuantity(line.getQuantity());
            productPage.clickAddToCart();
        }
        return success();
    }

    // --- unsupported inputs ---

    /**
     * The UI has no control for this input (no idempotency key, no paging controls, no shipping address, no
     * customer filter yet): API-channel scenarios only.
     */
    private static void requireNotSet(String input, Object value) {
        if (value != null) {
            throw new UnsupportedOperationException("The UI channel cannot send '" + input + "'; run this scenario on the API channel only");
        }
    }

    /** The browser session was replaced: no page is open any more. */
    private void resetPages() {
        currentPage = Page.NONE;
        homePage = null;
        newOrderPage = null;
        orderHistoryPage = null;
        orderDetailsPage = null;
        couponManagementPage = null;
    }

    // --- page navigation ---

    private HomePage getHomePage() {
        if (homePage == null || currentPage != Page.HOME) {
            homePage = client.openHomePage();
            currentPage = Page.HOME;
        }
        return homePage;
    }

    private Result<Void, SystemError> ensureOnNewOrderPage() {
        if (currentPage == Page.NEW_ORDER) {
            return success();
        }

        newOrderPage = getHomePage().clickNewOrder();
        currentPage = Page.NEW_ORDER;
        return success();
    }

    private Result<Void, SystemError> ensureOnCouponManagementPage() {
        return currentPage == Page.COUPON_MANAGEMENT ? success() : navigateToCouponManagementPage();
    }

    private Result<Void, SystemError> navigateToCouponManagementPage() {
        couponManagementPage = getHomePage().clickCouponManagement();
        currentPage = Page.COUPON_MANAGEMENT;
        return success();
    }

    private Result<Void, SystemError> ensureOnOrderDetailsPage(String orderNumber) {
        getHomePage();
        orderDetailsPage = client.openOrderDetailsPage(orderNumber);
        currentPage = Page.ORDER_DETAILS;

        return orderDetailsPage.getLoadResult(orderNumber);
    }

    private enum Page {
        NONE,
        HOME,
        NEW_ORDER,
        ORDER_HISTORY,
        ORDER_DETAILS,
        COUPON_MANAGEMENT
    }
}
