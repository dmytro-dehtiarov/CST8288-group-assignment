/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.business.equipment;

import cst8288.group1.ckc.business.maintenance.DiagnosticsSource;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentFaultRecord;

/**
 *
 * @author caela
 */
public class EquipmentAdapter implements DiagnosticsSource {
    private EquipmentVendor sensor = null;
    
    public EquipmentAdapter (EquipmentCategory category) {
        this.sensor = new EquipmentVendor(category);
    }
    
    @Override
    public EquipmentFaultRecord getStatus() {
        boolean hasFault = sensor.getFaultCode() != 0;
        
        return new EquipmentFaultRecord(hasFault, sensor.getFaultDescription());
    }
}
