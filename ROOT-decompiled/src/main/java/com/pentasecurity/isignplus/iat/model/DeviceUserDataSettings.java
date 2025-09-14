/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

public class DeviceUserDataSettings {
    private boolean enable00;
    private boolean enable01;
    private boolean enable02;
    private boolean enable10;
    private boolean enable11;
    private boolean enable12;
    private boolean enable13;
    private boolean enable14;
    private String name00;
    private String name01;
    private String name02;
    private String name10;
    private String name11;
    private String name12;
    private String name13;
    private String name14;

    public boolean isEnable00() {
        return this.enable00;
    }

    public boolean isEnable01() {
        return this.enable01;
    }

    public boolean isEnable02() {
        return this.enable02;
    }

    public boolean isEnable10() {
        return this.enable10;
    }

    public boolean isEnable11() {
        return this.enable11;
    }

    public boolean isEnable12() {
        return this.enable12;
    }

    public boolean isEnable13() {
        return this.enable13;
    }

    public boolean isEnable14() {
        return this.enable14;
    }

    public String getName00() {
        return this.name00;
    }

    public String getName01() {
        return this.name01;
    }

    public String getName02() {
        return this.name02;
    }

    public String getName10() {
        return this.name10;
    }

    public String getName11() {
        return this.name11;
    }

    public String getName12() {
        return this.name12;
    }

    public String getName13() {
        return this.name13;
    }

    public String getName14() {
        return this.name14;
    }

    public void setEnable00(boolean enable00) {
        this.enable00 = enable00;
    }

    public void setEnable01(boolean enable01) {
        this.enable01 = enable01;
    }

    public void setEnable02(boolean enable02) {
        this.enable02 = enable02;
    }

    public void setEnable10(boolean enable10) {
        this.enable10 = enable10;
    }

    public void setEnable11(boolean enable11) {
        this.enable11 = enable11;
    }

    public void setEnable12(boolean enable12) {
        this.enable12 = enable12;
    }

    public void setEnable13(boolean enable13) {
        this.enable13 = enable13;
    }

    public void setEnable14(boolean enable14) {
        this.enable14 = enable14;
    }

    public void setName00(String name00) {
        this.name00 = name00;
    }

    public void setName01(String name01) {
        this.name01 = name01;
    }

    public void setName02(String name02) {
        this.name02 = name02;
    }

    public void setName10(String name10) {
        this.name10 = name10;
    }

    public void setName11(String name11) {
        this.name11 = name11;
    }

    public void setName12(String name12) {
        this.name12 = name12;
    }

    public void setName13(String name13) {
        this.name13 = name13;
    }

    public void setName14(String name14) {
        this.name14 = name14;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DeviceUserDataSettings)) {
            return false;
        }
        DeviceUserDataSettings other = (DeviceUserDataSettings)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isEnable00() != other.isEnable00()) {
            return false;
        }
        if (this.isEnable01() != other.isEnable01()) {
            return false;
        }
        if (this.isEnable02() != other.isEnable02()) {
            return false;
        }
        if (this.isEnable10() != other.isEnable10()) {
            return false;
        }
        if (this.isEnable11() != other.isEnable11()) {
            return false;
        }
        if (this.isEnable12() != other.isEnable12()) {
            return false;
        }
        if (this.isEnable13() != other.isEnable13()) {
            return false;
        }
        if (this.isEnable14() != other.isEnable14()) {
            return false;
        }
        String this$name00 = this.getName00();
        String other$name00 = other.getName00();
        if (this$name00 == null ? other$name00 != null : !this$name00.equals(other$name00)) {
            return false;
        }
        String this$name01 = this.getName01();
        String other$name01 = other.getName01();
        if (this$name01 == null ? other$name01 != null : !this$name01.equals(other$name01)) {
            return false;
        }
        String this$name02 = this.getName02();
        String other$name02 = other.getName02();
        if (this$name02 == null ? other$name02 != null : !this$name02.equals(other$name02)) {
            return false;
        }
        String this$name10 = this.getName10();
        String other$name10 = other.getName10();
        if (this$name10 == null ? other$name10 != null : !this$name10.equals(other$name10)) {
            return false;
        }
        String this$name11 = this.getName11();
        String other$name11 = other.getName11();
        if (this$name11 == null ? other$name11 != null : !this$name11.equals(other$name11)) {
            return false;
        }
        String this$name12 = this.getName12();
        String other$name12 = other.getName12();
        if (this$name12 == null ? other$name12 != null : !this$name12.equals(other$name12)) {
            return false;
        }
        String this$name13 = this.getName13();
        String other$name13 = other.getName13();
        if (this$name13 == null ? other$name13 != null : !this$name13.equals(other$name13)) {
            return false;
        }
        String this$name14 = this.getName14();
        String other$name14 = other.getName14();
        return !(this$name14 == null ? other$name14 != null : !this$name14.equals(other$name14));
    }

    protected boolean canEqual(Object other) {
        return other instanceof DeviceUserDataSettings;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isEnable00() ? 79 : 97);
        result = result * 59 + (this.isEnable01() ? 79 : 97);
        result = result * 59 + (this.isEnable02() ? 79 : 97);
        result = result * 59 + (this.isEnable10() ? 79 : 97);
        result = result * 59 + (this.isEnable11() ? 79 : 97);
        result = result * 59 + (this.isEnable12() ? 79 : 97);
        result = result * 59 + (this.isEnable13() ? 79 : 97);
        result = result * 59 + (this.isEnable14() ? 79 : 97);
        String $name00 = this.getName00();
        result = result * 59 + ($name00 == null ? 43 : $name00.hashCode());
        String $name01 = this.getName01();
        result = result * 59 + ($name01 == null ? 43 : $name01.hashCode());
        String $name02 = this.getName02();
        result = result * 59 + ($name02 == null ? 43 : $name02.hashCode());
        String $name10 = this.getName10();
        result = result * 59 + ($name10 == null ? 43 : $name10.hashCode());
        String $name11 = this.getName11();
        result = result * 59 + ($name11 == null ? 43 : $name11.hashCode());
        String $name12 = this.getName12();
        result = result * 59 + ($name12 == null ? 43 : $name12.hashCode());
        String $name13 = this.getName13();
        result = result * 59 + ($name13 == null ? 43 : $name13.hashCode());
        String $name14 = this.getName14();
        result = result * 59 + ($name14 == null ? 43 : $name14.hashCode());
        return result;
    }

    public String toString() {
        return "DeviceUserDataSettings(enable00=" + this.isEnable00() + ", enable01=" + this.isEnable01() + ", enable02=" + this.isEnable02() + ", enable10=" + this.isEnable10() + ", enable11=" + this.isEnable11() + ", enable12=" + this.isEnable12() + ", enable13=" + this.isEnable13() + ", enable14=" + this.isEnable14() + ", name00=" + this.getName00() + ", name01=" + this.getName01() + ", name02=" + this.getName02() + ", name10=" + this.getName10() + ", name11=" + this.getName11() + ", name12=" + this.getName12() + ", name13=" + this.getName13() + ", name14=" + this.getName14() + ")";
    }
}
