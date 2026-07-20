package com.cosmos.dbd.config;

import java.util.List;

/**
 * Validates configuration data.
 * Checks for required keys, valid value ranges, etc.
 */
public interface ConfigValidator {

    /**
     * Validate the configuration.
     *
     * @param config The configuration to validate
     * @return True if valid, false otherwise
     */
    boolean validate(Config config);

    /**
     * Get list of validation errors.
     * Only valid after calling validate() and receiving false.
     *
     * @return List of error messages
     */
    List<String> getErrors();
}
