package com.apisentinel.automation.base;

import com.apisentinel.automation.utils.DbHelper;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;

public abstract class BaseDbTest extends BaseRestTest {

    @BeforeClass(alwaysRun = true)
    public void verifyDatabaseConnection() {
        if (!DbHelper.isReachable()) {
            throw new SkipException("Database JDBC endpoint is not reachable in this environment; skipping DB reconciliation suite.");
        }
    }
}
