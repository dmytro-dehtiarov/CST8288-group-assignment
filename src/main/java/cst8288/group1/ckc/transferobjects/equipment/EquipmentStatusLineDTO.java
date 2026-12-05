/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.transferobjects.equipment;

import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import java.io.Serializable;
import java.util.List;

/**
 * Transfer object carrying an equipment status line, including the current
 * user, elapsed time, and consumables used.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public class EquipmentStatusLineDTO implements Serializable {
    private EquipmentDTO equipment;
    private String currentUserName;
    private long elapsedMinutes;
    
    // Consumables used with the equipment.
    List<Consumable> consumablesUsed;

    /**
     * Creates an empty equipment status line; fill it with the setters.
     */
    public EquipmentStatusLineDTO() {
    }

    /**
     * Returns the equipment.
     *
     * @return the equipment
     */
    public EquipmentDTO getEquipment() {
        return equipment;
    }

    /**
     * Sets the equipment.
     *
     * @param equipment the equipment
     */
    public void setEquipment(EquipmentDTO equipment) {
        this.equipment = equipment;
    }

    /**
     * Returns the current user name.
     *
     * @return the current user name
     */
    public String getCurrentUserName() {
        return currentUserName;
    }

    /**
     * Sets the current user name.
     *
     * @param currentUserName the current user name
     */
    public void setCurrentUserName(String currentUserName) {
        this.currentUserName = currentUserName;
    }

    /**
     * Returns the elapsed time in minutes.
     *
     * @return the elapsed time in minutes
     */
    public long getElapsedMinutes() {
        return elapsedMinutes;
    }

    /**
     * Sets the elapsed time in minutes.
     *
     * @param elapsedMinutes the elapsed time in minutes
     */
    public void setElapsedMinutes(long elapsedMinutes) {
        this.elapsedMinutes = elapsedMinutes;
    }

    /**
     * Returns the consumables used with the equipment.
     * @return the list of consumables used, or null if not set
     */
    public List<Consumable> getConsumablesUsed() {
        return consumablesUsed;
    }

    /**
     * Sets the consumables used with the equipment.
     * @param consumablesUsed the list of consumables used
     */
    public void setConsumablesUsed(List<Consumable> consumablesUsed) {
        this.consumablesUsed = consumablesUsed;
    }
    

}
