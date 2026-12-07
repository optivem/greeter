package com.mycompany.mygreeter.backend.testkit.dsl.core.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.mygreeter.backend.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.backend.testkit.driver.port.external.clock.ClockDriver;
import com.mycompany.mygreeter.backend.testkit.driver.port.external.erp.ErpDriver;
import com.mycompany.mygreeter.backend.testkit.driver.adapter.sut.SutClockReader;
import com.mycompany.mygreeter.backend.testkit.driver.adapter.sut.SutErpReader;
import com.mycompany.mygreeter.backend.testkit.driver.adapter.sut.SutTaxReader;
import com.mycompany.mygreeter.backend.testkit.driver.port.external.tax.TaxDriver;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.external.clock.ClockDsl;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.external.erp.ErpDsl;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.external.tax.TaxDsl;

public class UseCaseDsl {

    private final MyGreeterDsl myGreeter;
    private final ErpDsl erp;
    private final TaxDsl tax;
    private final ClockDsl clock;
    private final SutErpReader sutErp;
    private final SutTaxReader sutTax;
    private final SutClockReader sutClock;

    public UseCaseDsl(
            MyGreeterDriver backendDriver,
            ObjectMapper objectMapper,
            ErpDriver erpStubDriver,
            TaxDriver taxStubDriver,
            ClockDriver clockStubDriver,
            SutErpReader sutErp,
            SutTaxReader sutTax,
            SutClockReader sutClock) {
        this.myGreeter = new MyGreeterDsl(backendDriver, objectMapper);
        this.erp = new ErpDsl(erpStubDriver);
        this.tax = new TaxDsl(taxStubDriver);
        this.clock = new ClockDsl(clockStubDriver);
        this.sutErp = sutErp;
        this.sutTax = sutTax;
        this.sutClock = sutClock;
    }

    public MyGreeterDsl myGreeter() {
        return myGreeter;
    }

    public ErpDsl erp() {
        return erp;
    }

    public TaxDsl tax() {
        return tax;
    }

    public ClockDsl clock() {
        return clock;
    }

    public SutErpReader sutErp() {
        return sutErp;
    }

    public SutTaxReader sutTax() {
        return sutTax;
    }

    public SutClockReader sutClock() {
        return sutClock;
    }
}
