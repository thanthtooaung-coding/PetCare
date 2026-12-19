package com.elysha.petcare.viewmodel;

import com.elysha.petcare.utils.Validators;

/** Validation result for a form: one {@link Validators} code per field (OK = no error). */
public class FormErrors {
    public int name = Validators.OK;
    public int email = Validators.OK;
    public int password = Validators.OK;
    public int confirm = Validators.OK;
    public int species = Validators.OK;
    public int weight = Validators.OK;
    public int date = Validators.OK;
    public int time = Validators.OK;
    public int pet = Validators.OK;
    public int title = Validators.OK;
    public int days = Validators.OK;
    public int phone = Validators.OK;

    public boolean hasErrors() {
        return name != Validators.OK || email != Validators.OK || password != Validators.OK
                || confirm != Validators.OK || species != Validators.OK || weight != Validators.OK
                || date != Validators.OK || time != Validators.OK || pet != Validators.OK
                || title != Validators.OK || days != Validators.OK || phone != Validators.OK;
    }
}
