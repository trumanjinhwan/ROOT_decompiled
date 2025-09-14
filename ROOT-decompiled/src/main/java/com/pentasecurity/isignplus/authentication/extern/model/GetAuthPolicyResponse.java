/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.AuthPolicy;

public interface GetAuthPolicyResponse {
    public <T extends AuthPolicy> T getAuthPolicy(Class<T> var1);
}
