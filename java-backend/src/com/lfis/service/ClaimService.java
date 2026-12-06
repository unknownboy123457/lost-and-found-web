package com.lfis.service;

import com.lfis.exception.ResourceNotFoundException;
import com.lfis.exception.ValidationException;
import com.lfis.model.Claim;
import com.lfis.model.Item;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;

/**
 * Handles ownership claim submission, listing, and approval/rejection.
 */
public class ClaimService {
    private final DataStorage storage;
    private final ItemService itemService;

    public ClaimService(DataStorage storage, ItemService itemService) {
        this.storage = storage;
        this.itemService = itemService;
    }

    public Claim submitClaim(int itemId, int claimantId, String claimantName, String claimantMobile, String proofDescription)
            throws ValidationException, ResourceNotFoundException {
        if (proofDescription == null || proofDescription.trim().isEmpty()) {
            throw new ValidationException("Proof of ownership description is required.");
        }
        Item item = itemService.getItemById(itemId);
        if (item.getStatus() == Item.STATUS_CLAIMED) {
            throw new ValidationException("This item has already been claimed.");
        }

        Claim claim = new Claim();
        claim.setItemId(itemId);
        claim.setClaimantId(claimantId);
        claim.setClaimantName(claimantName != null ? claimantName.trim() : "Guest");
        claim.setClaimantMobile(claimantMobile != null ? claimantMobile.trim() : "");
        claim.setProofDescription(proofDescription.trim());
        claim.setStatus(Claim.STATUS_PENDING);

        return storage.saveClaim(claim);
    }

    public ArrayList<Claim> getAllClaims() {
        return storage.getClaims();
    }

    public Claim updateClaimStatus(int claimId, String status, String adminNotes) throws ResourceNotFoundException, ValidationException {
        if (!Claim.STATUS_APPROVED.equalsIgnoreCase(status)
                && !Claim.STATUS_REJECTED.equalsIgnoreCase(status)
                && !Claim.STATUS_PENDING.equalsIgnoreCase(status)) {
            throw new ValidationException("Invalid claim status.");
        }

        Claim target = null;
        for (Claim c : storage.getClaims()) {
            if (c.getId() == claimId) {
                target = c;
                break;
            }
        }
        if (target == null) {
            throw new ResourceNotFoundException("Claim not found with ID: " + claimId);
        }

        target.setStatus(status);
        if (adminNotes != null) {
            target.setAdminNotes(adminNotes.trim());
        }
        storage.saveClaim(target);

        if (Claim.STATUS_APPROVED.equalsIgnoreCase(status)) {
            itemService.updateStatus(target.getItemId(), Item.STATUS_CLAIMED);
        }
        return target;
    }
}
