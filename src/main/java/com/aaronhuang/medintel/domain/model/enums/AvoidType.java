/*
 * AvoidType.java - Enum representation of categories of items that can be avoided 
 * Not used currently but can be expanded in the future to include other types of avoidances (e.g., activities, pregnancy, etc.). 
*/
package com.aaronhuang.medintel.domain.model.enums;

/**
 * Categories of items that can be avoided.
 */
public enum AvoidType {
    /** Avoid a food item. */
    FOOD,
    /** Avoid another medication. */
    MEDICATION
}
