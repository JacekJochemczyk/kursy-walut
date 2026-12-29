package pl.kursywalut.backend.bdd;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.ConfigurationParameter;

@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(
        key = "cucumber.glue",
        value = "pl.kursywalut.backend.bdd"
)
@ConfigurationParameter(
        key = "cucumber.plugin",
        value = "pretty,summary"
)
public class RunCucumberTest {
}