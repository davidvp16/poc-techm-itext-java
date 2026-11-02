package com.example.pdf.handlers.html;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

/**
 * Handler responsible for processing HTML templates using SpringTemplateEngine
 * and populating them with request DTOs / models.
 */
@Component
public class HtmlDocumentHandler {

    private final SpringTemplateEngine templateEngine;
    private String cachedCssContent;

    public HtmlDocumentHandler(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    /**
     * Renders a Thymeleaf HTML template using a model object named "data".
     *
     * @param templatePath the path to the template relative to template resolver
     *                     roots (e.g. "reports/invoice-report")
     * @param model        the request DTO or model object
     * @param <T>          model type
     * @return the rendered HTML string
     */
    public <T> String render(String templatePath, T model) {
        return render(templatePath, model, Locale.US);
    }

    /**
     * Renders a Thymeleaf HTML template using a model object named "data" and a
     * specified locale.
     * Injects cssContent so templates can embed styles directly within
     * <style th:text="${cssContent}"></style>.
     *
     * @param templatePath the path to the template
     * @param model        the request DTO or model object
     * @param locale       locale for date/currency formatting
     * @param <T>          model type
     * @return the rendered HTML string
     */
    public <T> String render(String templatePath, T model, Locale locale) {
        Context context = new Context(locale != null ? locale : Locale.US);
        context.setVariable("data", model);
        context.setVariable("cssContent", getCssContent());
        return templateEngine.process(templatePath, context);
    }

    /**
     * Renders a Thymeleaf HTML template with arbitrary context variables.
     *
     * @param templatePath the path to the template
     * @param variables    map of variables to populate in the Thymeleaf context
     * @param locale       locale for formatting
     * @return the rendered HTML string
     */
    public String renderWithVariables(String templatePath, Map<String, Object> variables, Locale locale) {
        Context context = new Context(locale != null ? locale : Locale.US);
        if (variables != null) {
            context.setVariables(variables);
        }
        if (!context.containsVariable("cssContent")) {
            context.setVariable("cssContent", getCssContent());
        }
        return templateEngine.process(templatePath, context);
    }

    private synchronized String getCssContent() {
        if (cachedCssContent == null) {
            try {
                var resource = new ClassPathResource("templates/styles/pdf-theme.css");
                try (InputStream inputStream = resource.getInputStream()) {
                    cachedCssContent = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                }
            } catch (Exception e) {
                // If CSS cannot be read from classpath, fallback to empty string
                cachedCssContent = "";
            }
        }
        return cachedCssContent;
    }
}
