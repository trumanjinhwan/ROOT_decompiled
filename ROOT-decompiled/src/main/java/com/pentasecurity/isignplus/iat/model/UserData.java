/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

public class UserData {
    private String data00;
    private String data01;
    private String data02;
    private String data10;
    private String data11;
    private String data12;
    private String data13;
    private String data14;

    public String getData00() {
        return this.data00;
    }

    public String getData01() {
        return this.data01;
    }

    public String getData02() {
        return this.data02;
    }

    public String getData10() {
        return this.data10;
    }

    public String getData11() {
        return this.data11;
    }

    public String getData12() {
        return this.data12;
    }

    public String getData13() {
        return this.data13;
    }

    public String getData14() {
        return this.data14;
    }

    public void setData00(String data00) {
        this.data00 = data00;
    }

    public void setData01(String data01) {
        this.data01 = data01;
    }

    public void setData02(String data02) {
        this.data02 = data02;
    }

    public void setData10(String data10) {
        this.data10 = data10;
    }

    public void setData11(String data11) {
        this.data11 = data11;
    }

    public void setData12(String data12) {
        this.data12 = data12;
    }

    public void setData13(String data13) {
        this.data13 = data13;
    }

    public void setData14(String data14) {
        this.data14 = data14;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UserData)) {
            return false;
        }
        UserData other = (UserData)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$data00 = this.getData00();
        String other$data00 = other.getData00();
        if (this$data00 == null ? other$data00 != null : !this$data00.equals(other$data00)) {
            return false;
        }
        String this$data01 = this.getData01();
        String other$data01 = other.getData01();
        if (this$data01 == null ? other$data01 != null : !this$data01.equals(other$data01)) {
            return false;
        }
        String this$data02 = this.getData02();
        String other$data02 = other.getData02();
        if (this$data02 == null ? other$data02 != null : !this$data02.equals(other$data02)) {
            return false;
        }
        String this$data10 = this.getData10();
        String other$data10 = other.getData10();
        if (this$data10 == null ? other$data10 != null : !this$data10.equals(other$data10)) {
            return false;
        }
        String this$data11 = this.getData11();
        String other$data11 = other.getData11();
        if (this$data11 == null ? other$data11 != null : !this$data11.equals(other$data11)) {
            return false;
        }
        String this$data12 = this.getData12();
        String other$data12 = other.getData12();
        if (this$data12 == null ? other$data12 != null : !this$data12.equals(other$data12)) {
            return false;
        }
        String this$data13 = this.getData13();
        String other$data13 = other.getData13();
        if (this$data13 == null ? other$data13 != null : !this$data13.equals(other$data13)) {
            return false;
        }
        String this$data14 = this.getData14();
        String other$data14 = other.getData14();
        return !(this$data14 == null ? other$data14 != null : !this$data14.equals(other$data14));
    }

    protected boolean canEqual(Object other) {
        return other instanceof UserData;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $data00 = this.getData00();
        result = result * 59 + ($data00 == null ? 43 : $data00.hashCode());
        String $data01 = this.getData01();
        result = result * 59 + ($data01 == null ? 43 : $data01.hashCode());
        String $data02 = this.getData02();
        result = result * 59 + ($data02 == null ? 43 : $data02.hashCode());
        String $data10 = this.getData10();
        result = result * 59 + ($data10 == null ? 43 : $data10.hashCode());
        String $data11 = this.getData11();
        result = result * 59 + ($data11 == null ? 43 : $data11.hashCode());
        String $data12 = this.getData12();
        result = result * 59 + ($data12 == null ? 43 : $data12.hashCode());
        String $data13 = this.getData13();
        result = result * 59 + ($data13 == null ? 43 : $data13.hashCode());
        String $data14 = this.getData14();
        result = result * 59 + ($data14 == null ? 43 : $data14.hashCode());
        return result;
    }

    public String toString() {
        return "UserData(data00=" + this.getData00() + ", data01=" + this.getData01() + ", data02=" + this.getData02() + ", data10=" + this.getData10() + ", data11=" + this.getData11() + ", data12=" + this.getData12() + ", data13=" + this.getData13() + ", data14=" + this.getData14() + ")";
    }
}
