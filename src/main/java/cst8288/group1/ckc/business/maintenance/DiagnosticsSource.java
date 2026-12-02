/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cst8288.group1.ckc.business.maintenance;

import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentRecord;


/**
 *
 * @author caela
 */
public interface DiagnosticsSource {
    
    public EquipmentRecord getStatus(EquipmentCategory category);
    
}
