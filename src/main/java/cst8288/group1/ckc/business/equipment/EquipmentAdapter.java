/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.business.equipment;

import cst8288.group1.ckc.business.maintenance.DiagnosticsSource;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentFaultRecord;

/**
 * Adapts a simulated vendor sensor to the application's diagnostics interface.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public class EquipmentAdapter implements DiagnosticsSource {
    private EquipmentVendor sensor = null;
    
    /**
     * Creates an adapter with a new simulated sensor for the given category.
     *
     * @param category the equipment category used to describe a fault
     */
    public EquipmentAdapter (EquipmentCategory category) {
        this.sensor = new EquipmentVendor(category);
    }
    
    /**
     * Converts the vendor fault code and description to an application record.
     *
     * @return the simulated fault status and description
     */
    @Override
    public EquipmentFaultRecord getStatus() {
        boolean hasFault = sensor.getFaultCode() != 0;
        
        return new EquipmentFaultRecord(hasFault, sensor.getFaultDescription());
    }
}
