package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.dtos.SpeakerCreateDTO;
import at.qe.skeleton.dtos.SpeakerDTO;
import at.qe.skeleton.mappers.SpeakerCreateMapper;
import at.qe.skeleton.mappers.SpeakerMapper;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SpeakerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@Tag(name = "Speaker Controller")
@RestController
@RequestMapping("/api/speaker")
public class SpeakerController {

    private final SpeakerService speakerService;

    private final SpeakerMapper speakerMapper;

    private final SpeakerCreateMapper speakerCreateMapper;

    private final CommonService commonService;

    @Autowired
    public SpeakerController(SpeakerService speakerService, SpeakerMapper speakerMapper, SpeakerCreateMapper speakerCreateMapper, CommonService commonService) {
        this.speakerService = speakerService;
        this.speakerMapper = speakerMapper;
        this.speakerCreateMapper = speakerCreateMapper;
        this.commonService = commonService;
    }


    @Operation(summary = "Get all Speakers", description = "Fetch all speakers of the system")
    @ApiResponse(responseCode = "200", description = "Fetched all speakers successfully")
    @ApiResponse(responseCode = "404", description = "No speakers found")
    @ApiResponse(responseCode = "409", description = "User is not authenticated to fetch all speakers of the system")
    @GetMapping("")
    public ResponseEntity<Collection<SpeakerDTO>> getAllSpeakers(){
        return ResponseEntity.ok(speakerService.findAll().stream().map(speakerMapper::mapTo).toList());
    }

    @Operation(summary = "Get all Speakers by room", description = "Fetch all speakers of a specific room by id")
    @ApiResponse(responseCode = "200", description = "Fetched all speakers of the room successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no room was found")
    @ApiResponse(responseCode = "409", description = "User is not authenticated to access information about this room")
    @GetMapping("/room/{id}")
    public ResponseEntity<Collection<SpeakerDTO>> getSpeakerByRoom(
            @Parameter(description = "Id of the room") @PathVariable Long id){
        return ResponseEntity.ok(speakerService.findSpeakerByRoom(commonService.loadRoom(id)).stream().map(speakerMapper::mapTo).toList());
    }
    @Operation(summary = "Get a Speaker", description = "Fetch a speakers by id")
    @ApiResponse(responseCode = "200", description = "Fetched speaker successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no speaker was found")
    @ApiResponse(responseCode = "409", description = "User is not authenticated to access information about this speaker")
    @GetMapping("/{id}")
    public ResponseEntity<SpeakerDTO> getSpeaker(
            @Parameter(description = "Id of the speaker") @PathVariable Long id){
        return ResponseEntity.ok(speakerMapper.mapTo(commonService.loadSpeaker(id)));
    }

    @Operation(summary = "Get all visible Speakers", description = "Get all visible Speakers for a User")
    @ApiResponse(responseCode = "200", description = "Fetched all Speakers of the User successfully")
    @GetMapping("/visible")
    public ResponseEntity<Collection<SpeakerDTO>> getVisibleSensorStations(){
        return ResponseEntity.ok(speakerService.getAllVisibleSpeakers().stream().map(speakerMapper::mapTo).toList());
    }

    @Operation(summary = "update a speaker", description = "Update a specific speaker by id with a SpeakerDTO")
    @ApiResponse(responseCode = "200", description = "Updated the speaker successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no speaker was found")
    @ApiResponse(responseCode = "400", description = "The given SpeakerDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The updated Speaker violates one or more constraints")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to update the given Speaker")
    @PatchMapping("/{id}")
    public ResponseEntity<SpeakerDTO> updateSpeaker(
            @Parameter(description = "id of the speaker") @PathVariable Long id,
            @Valid @RequestBody SpeakerDTO speakerDTO){
        return ResponseEntity.ok(speakerMapper.mapTo(speakerService.saveSpeaker(speakerMapper.mapFrom(speakerDTO))));
    }
    @Operation(summary = "Create a speaker", description = "Create a new speaker with a SpeakerCreateDTO")
    @ApiResponse(responseCode = "200", description = "Created the speaker successfully")
    @ApiResponse(responseCode = "400", description = "The given SpeakerCreateDTO was invalid")
    @ApiResponse(responseCode = "409", description = "The created Speaker violates one or more constraints") @PostMapping("")
    public ResponseEntity<SpeakerDTO> createSpeaker(@Valid @RequestBody SpeakerCreateDTO speakerCreateDTO){
        return ResponseEntity.ok(speakerMapper.mapTo(speakerService.saveSpeaker(speakerCreateMapper.mapFrom(speakerCreateDTO))));
    }

    @Operation(summary = "Delete a speaker", description = "Delete a specific speaker by id")
    @ApiResponse(responseCode = "200", description = "Deleted the speaker successfully")
    @ApiResponse(responseCode = "404", description = "For the given id no speaker was found")
    @ApiResponse(responseCode = "409", description = "The Speaker could not be deleted")
    @ApiResponse(responseCode = "403", description = "The user is not authenticated to delete the given Speaker")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpeaker(
            @Parameter(description = "id of the speaker") @PathVariable Long id){
        speakerService.deleteSpeaker(commonService.loadSpeaker(id));
        return ResponseEntity.ok().build();
    }
}
