package com.mycompany.mygreeter.testkit.dsl.core.usecase;

import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.UserIdentity;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.BrowseCatalog;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.ManageCart;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.CheckOut;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.CheckAccessibility;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.ViewProduct;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.BrowseCoupons;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.BrowseCustomers;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.BrowseOrderHistory;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.CancelOrder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.DeliverOrder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.GoToMyGreeter;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.PlaceOrder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.PublishCoupon;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.SignUp;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.UpdateProfile;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.ViewOrder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.ViewProfile;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

import java.io.Closeable;

public class MyGreeterDsl implements Closeable {
    private final MyGreeterDriver driver;
    private final UseCaseContext context;

    public MyGreeterDsl(MyGreeterDriver driver, UseCaseContext context) {
        this.driver = driver;
        this.context = context;
    }

    @Override
    public void close() {
        Closer.close(driver);
    }

    public void actAs(UserIdentity identity) {
        driver.actAs(identity);
    }

    public GoToMyGreeter goToMyGreeter() {
        return new GoToMyGreeter(driver, context);
    }

    public PlaceOrder placeOrder() {
        return new PlaceOrder(driver, context);
    }

    public CancelOrder cancelOrder() {
        return new CancelOrder(driver, context);
    }

    public DeliverOrder deliverOrder() {
        return new DeliverOrder(driver, context);
    }

    public ViewOrder viewOrder() {
        return new ViewOrder(driver, context);
    }

    public BrowseOrderHistory browseOrderHistory() {
        return new BrowseOrderHistory(driver, context);
    }

    public PublishCoupon publishCoupon() {
        return new PublishCoupon(driver, context);
    }

    public BrowseCoupons browseCoupons() {
        return new BrowseCoupons(driver, context);
    }

    public BrowseCustomers browseCustomers() {
        return new BrowseCustomers(driver, context);
    }

    public ViewProfile viewProfile() {
        return new ViewProfile(driver, context);
    }

    public UpdateProfile updateProfile() {
        return new UpdateProfile(driver, context);
    }

    public SignUp signUp() {
        return new SignUp(driver, context);
    }

    public BrowseCatalog browseCatalog() {
        return new BrowseCatalog(driver, context);
    }

    public ViewProduct viewProduct() {
        return new ViewProduct(driver, context);
    }

    public ManageCart manageCart() {
        return new ManageCart(driver, context);
    }

    public CheckOut checkOut() {
        return new CheckOut(driver, context);
    }

    public CheckAccessibility checkAccessibility() {
        return new CheckAccessibility(driver, context);
    }
}
