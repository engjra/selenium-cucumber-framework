package runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
  features = "src/test/resources/features",
  glue = {"steps", "utils"},
  tags = "@smoke or @login or @signup or @content",
  plugin = {
    "pretty",
    "html:target/cucumber-report.html",
    "json:target/cucumber-report.json"
  }
)
public class FullTestRunner {
}
