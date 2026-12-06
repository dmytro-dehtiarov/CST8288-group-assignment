/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.business.equipment;

import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;

/**
 * Simulates a vendor sensor by choosing a fault status when it is created.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public class EquipmentVendor {
    
    private int faultCode;
    private EquipmentCategory category;
    
    private static final double FAULT_PROBABILITY = 0.1;
    
    /**
     * Creates a sensor with a 10% chance of reporting a fault. The chosen code
     * stays the same for this sensor instance.
     *
     * @param category the equipment category used to describe a fault
     */
    public EquipmentVendor(EquipmentCategory category) {
        this.category = category;
        this.faultCode = Math.random() < FAULT_PROBABILITY ? 1 : 0;
    }
    
    /**
     * Returns the simulated vendor fault code.
     *
     * @return 0 if there is no fault, or 1 if there is a fault
     */
    public int getFaultCode() {
        return this.faultCode;
    }
    
    /**
     * Returns a description based on the equipment category when a fault exists.
     *
     * @return the fault description, or {@code null} if there is no fault
     */
    public String getFaultDescription() {
        String faultDescription = null;
        
        if (this.faultCode == 0) {
            return faultDescription;
        }
        
        switch(category) {
            case OVEN:
                faultDescription = "Oven Fan Failure.";
                break;
            case MIXER:
                faultDescription = "Mixer Motor Failure.";
                break;
            case DOUGH_SHEETER:
                faultDescription = "Roller Failure.";
                break;
            case PROOFER:
                faultDescription = "Heating Element Failure.";
                break;
            case COOLER:
                faultDescription = "Coolant Failure.";
                break;
            default:
                faultDescription = "Unknown Failure.";
                break;
        }
        
        return faultDescription;
    }
}
