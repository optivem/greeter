package com.mycompany.mygreeter.testkit.dsl.core.scenario.given;

import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.DefaultGivens;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.then.ThenImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenClockImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenCouponImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenCountryImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenErpImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenOrderImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenProductImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenProductsImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenPromotionImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenProfileImpl;
import com.mycompany.mygreeter.testkit.dsl.port.given.GivenStage;
import com.mycompany.mygreeter.testkit.dsl.port.then.ThenStage;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.when.WhenImpl;

import java.util.ArrayList;
import java.util.List;

public class GivenImpl implements GivenStage {
    private final UseCaseDsl app;
    private final ScenarioDslImpl scenario;
    private GivenClockImpl clock;
    private GivenErpImpl erp;
    private GivenPromotionImpl promotion;
    private final List<GivenProductImpl> products;
    private final List<GivenProductsImpl> productLists;
    private final List<GivenOrderImpl> orders;
    private final List<GivenCountryImpl> countries;
    private final List<GivenCouponImpl> coupons;
    private final List<GivenProfileImpl> profiles;
    private final DefaultGivens defaults;

    public GivenImpl(UseCaseDsl app, ScenarioDslImpl scenario) {
        this.app = app;
        this.scenario = scenario;
        this.defaults = new DefaultGivens(app);
        this.clock = null;
        this.promotion = new GivenPromotionImpl(this);
        this.products = new ArrayList<>();
        this.productLists = new ArrayList<>();
        this.orders = new ArrayList<>();
        this.countries = new ArrayList<>();
        this.coupons = new ArrayList<>();
        this.profiles = new ArrayList<>();
    }

    @Override
    public GivenErpImpl erp() {
        erp = new GivenErpImpl(this);
        return erp;
    }

    public GivenProductImpl product() {
        defaults.markProduct();
        var product = new GivenProductImpl(this);
        products.add(product);
        return product;
    }

    /** Stages the ERP product list; it replaces the default product, so a list scenario sees only what it stages. */
    public GivenProductsImpl products() {
        defaults.markProduct();
        var productList = new GivenProductsImpl(this);
        productLists.add(productList);
        return productList;
    }

    public GivenOrderImpl order() {
        defaults.markOrder();
        var order = new GivenOrderImpl(this);
        orders.add(order);
        return order;
    }

    public GivenClockImpl clock() {
        defaults.markClock();
        clock = new GivenClockImpl(this);
        return clock;
    }

    @Override
    public GivenPromotionImpl promotion() {
        promotion = new GivenPromotionImpl(this);
        return promotion;
    }

    public GivenCountryImpl country() {
        defaults.markTaxRate();
        var country = new GivenCountryImpl(this);
        countries.add(country);
        return country;
    }

    public GivenCouponImpl coupon() {
        defaults.markCoupon();
        var coupon = new GivenCouponImpl(this);
        coupons.add(coupon);
        return coupon;
    }

    public GivenProfileImpl profile() {
        var profile = new GivenProfileImpl(this);
        profiles.add(profile);
        return profile;
    }

    public WhenImpl when() {
        setup();
        return new WhenImpl(app, scenario, defaults, stagedProducts());
    }

    private StagedProducts stagedProducts() {
        return new StagedProducts() {
            @Override
            public void changePrice(String skuAlias, String unitPrice) {
                changeProductPrice(skuAlias, unitPrice);
            }

            @Override
            public void withdraw(String skuAlias) {
                withdrawProduct(skuAlias);
            }
        };
    }

    private void withdrawProduct(String skuAlias) {
        if (productLists.isEmpty()) {
            StagedProducts.NONE.withdraw(skuAlias);
        }
        for (var productList : productLists) {
            productList.executeWithout(app, skuAlias);
        }
        app.erp().returnsProductNotFound().sku(skuAlias).execute().shouldSucceed();
    }

    private void changeProductPrice(String skuAlias, String unitPrice) {
        if (productLists.isEmpty()) {
            StagedProducts.NONE.changePrice(skuAlias, unitPrice);
        }
        for (var productList : productLists) {
            productList.executeWithPrice(app, skuAlias, unitPrice);
        }
    }

    public ThenStage then() {
        setup();
        return new ThenImpl(app);
    }

    private void setup() {
        setupClock();
        setupErp();
        setupTax();
        setupPromotion();
        setupMyGreeter();
    }

    private void setupPromotion() {
        promotion.execute(app);
        defaults.markPromotion();
    }

    private void setupClock() {
        if (clock != null) {
            clock.execute(app);
        }
    }

    private void setupErp() {
        for (var product : products) {
            product.execute(app);
        }
        for (var productList : productLists) {
            productList.execute(app);
        }
        if (erp != null) {
            erp.execute(app);
        }
    }

    private void setupTax() {
        for (var country : countries) {
            country.execute(app);
        }
    }

    private void setupMyGreeter() {
        setupCoupons();
        setupOrders();
        setupProfiles();
    }

    private void setupProfiles() {
        for (var profile : profiles) {
            profile.execute(app);
        }
    }

    private void setupCoupons() {
        defaults.ensure(false);

        for (var coupon : coupons) {
            coupon.execute(app);
        }
    }

    private void setupOrders() {
        for (var order : orders) {
            order.execute(app);
        }
    }
}
