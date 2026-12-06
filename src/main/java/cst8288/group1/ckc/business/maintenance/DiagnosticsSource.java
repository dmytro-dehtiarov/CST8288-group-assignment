/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cst8288.group1.ckc.business.maintenance;

import cst8288.group1.ckc.transferobjects.equipment.EquipmentFaultRecord;


/**
 * Provides equipment diagnostic readings in the application's format.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public interface DiagnosticsSource {
    
    /**
     * Reads the equipment's diagnostic status.
     *
     * @return the fault status and its description, if any
     */
    public EquipmentFaultRecord getStatus();
    
}
