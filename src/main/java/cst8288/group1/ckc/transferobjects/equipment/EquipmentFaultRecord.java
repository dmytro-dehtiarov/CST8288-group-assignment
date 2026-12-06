/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.transferobjects.equipment;

/**
 * Carries an equipment diagnostic result.
 *
 * @param hasFault whether a fault was detected
 * @param faultDescription a description of the fault, or {@code null} if none was detected
 * @author Andrew Caelan Roberge-Toll
 */
public record EquipmentFaultRecord (boolean hasFault, String faultDescription){
    
}
