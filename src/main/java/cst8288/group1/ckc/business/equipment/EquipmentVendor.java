/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.business.equipment;

import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;

/**
 *
 * @author caela
 */
public class EquipmentVendor {
    
    private int faultCode;
    private EquipmentCategory category;
    
    private static final double FAULT_PROBABILITY = 0.1;
    
    public EquipmentVendor(EquipmentCategory category) {
        this.category = category;
        this.faultCode = Math.random() < FAULT_PROBABILITY ? 1 : 0;
    }
    
    // get fault code
    public int getFaultCode() {
        return this.faultCode;
    }
    
    // fault description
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
