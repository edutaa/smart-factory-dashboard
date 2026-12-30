package com.smartfactory.backend.machine;

import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller für die Verwaltung der Maschinen.
 *
 * Stellt CRUD-Endpunkte bereit, über die das Frontend
 * Maschinen abrufen, anlegen, bearbeiten und löschen kann.
 */
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/machines")
public class MachineController {

    private final MachineService machineService;

    public MachineController(MachineService machineService) {
        this.machineService = machineService;
    }

    /**
     * Liefert alle gespeicherten Maschinen.
     *
     * @return Liste aller Maschinen
     */
    @GetMapping
    public List<Machine> getMachines() {

        return machineService.getAllMachines();

    }

    /**
     * Erstellt eine neue Maschine.
     *
     * @param machine Maschinenobjekt aus dem Request Body
     * @return Gespeicherte Maschine
     */
    @PostMapping
    public Machine createMachine(
            @RequestBody Machine machine) {

        return machineService.createMachine(machine);

    }

    /**
     * Aktualisiert die Daten einer bestehenden Maschine.
     *
     * @param id ID der zu aktualisierenden Maschine
     * @param machine Neue Maschinendaten
     * @return Aktualisierte Maschine
     */
    @PutMapping("/{id}")
    public Machine updateMachine(
            @PathVariable Long id,
            @RequestBody Machine machine) {

        return machineService.updateMachine(id, machine);
    }

    /**
     * Löscht eine Maschine anhand ihrer ID.
     *
     * @param id ID der zu löschenden Maschine
     */
    @DeleteMapping("/{id}")
    public void deleteMachine(
            @PathVariable Long id) {

        machineService.deleteMachine(id);
    }

}