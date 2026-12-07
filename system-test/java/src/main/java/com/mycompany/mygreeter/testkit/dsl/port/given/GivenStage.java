package com.mycompany.mygreeter.testkit.dsl.port.given;

import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenClock;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenCoupon;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenCountry;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenErp;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenOrder;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenProduct;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenProducts;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenPromotion;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenProfile;
import com.mycompany.mygreeter.testkit.dsl.port.then.ThenStage;
import com.mycompany.mygreeter.testkit.dsl.port.when.WhenStage;

public interface GivenStage {
    GivenClock clock();

    GivenErp erp();

    GivenProduct product();

    GivenProducts products();

    GivenPromotion promotion();

    GivenOrder order();

    GivenCountry country();

    GivenCoupon coupon();

    GivenProfile profile();

    WhenStage when();

    ThenStage then();
}
