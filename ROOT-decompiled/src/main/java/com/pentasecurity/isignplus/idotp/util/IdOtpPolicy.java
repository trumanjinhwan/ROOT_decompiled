/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 */
package com.pentasecurity.isignplus.idotp.util;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;

public class IdOtpPolicy {
    private static final int DEFAULT_OTP_POLICY_TIME_STEP = 30;
    private static final int DEFAULT_OTP_POLICY_TIME_STEP_WINDOW = 1;
    public int timeStep;
    public int timeStepWindow;

    public static IdOtpPolicy createInstance(ConfigService configService) {
        return new IdOtpPolicy(configService);
    }

    private IdOtpPolicy(ConfigService configService) {
        try {
            this.timeStep = configService.getInt(ISignPlusConfigKey.OTP_POLICY_TIME_STEP_N.toString());
        }
        catch (Exception e) {
            this.timeStep = 30;
        }
        try {
            this.timeStepWindow = configService.getInt(ISignPlusConfigKey.OTP_POLICY_TIME_STEP_WINDOW_N.toString());
        }
        catch (Exception e) {
            this.timeStepWindow = 1;
        }
    }

    public int getTimeStep() {
        return this.timeStep;
    }

    public int getTimeStepWindow() {
        return this.timeStepWindow;
    }

    public void setTimeStep(int timeStep) {
        this.timeStep = timeStep;
    }

    public void setTimeStepWindow(int timeStepWindow) {
        this.timeStepWindow = timeStepWindow;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof IdOtpPolicy)) {
            return false;
        }
        IdOtpPolicy other = (IdOtpPolicy)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getTimeStep() != other.getTimeStep()) {
            return false;
        }
        return this.getTimeStepWindow() == other.getTimeStepWindow();
    }

    protected boolean canEqual(Object other) {
        return other instanceof IdOtpPolicy;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getTimeStep();
        result = result * 59 + this.getTimeStepWindow();
        return result;
    }

    public String toString() {
        return "IdOtpPolicy(timeStep=" + this.getTimeStep() + ", timeStepWindow=" + this.getTimeStepWindow() + ")";
    }
}
