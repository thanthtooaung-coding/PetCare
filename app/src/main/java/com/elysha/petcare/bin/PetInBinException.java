package com.elysha.petcare.bin;

/** A task or routine can't come back while its pet is still in the Recycle Bin. */
public class PetInBinException extends Exception {
    public PetInBinException() {
        super("The pet of this record is in the Recycle Bin");
    }
}
