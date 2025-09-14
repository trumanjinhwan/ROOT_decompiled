/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.securityqna.model;

import java.io.Serializable;

public class SecurityQnaVO
implements Serializable {
    private static final long serialVersionUID = 6972552073828903397L;
    private long sid;
    private String question;
    private String answer;

    public long getSid() {
        return this.sid;
    }

    public String getQuestion() {
        return this.question;
    }

    public String getAnswer() {
        return this.answer;
    }

    public void setSid(long sid) {
        this.sid = sid;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SecurityQnaVO)) {
            return false;
        }
        SecurityQnaVO other = (SecurityQnaVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getSid() != other.getSid()) {
            return false;
        }
        String this$question = this.getQuestion();
        String other$question = other.getQuestion();
        if (this$question == null ? other$question != null : !this$question.equals(other$question)) {
            return false;
        }
        String this$answer = this.getAnswer();
        String other$answer = other.getAnswer();
        return !(this$answer == null ? other$answer != null : !this$answer.equals(other$answer));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SecurityQnaVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        long $sid = this.getSid();
        result = result * 59 + (int)($sid >>> 32 ^ $sid);
        String $question = this.getQuestion();
        result = result * 59 + ($question == null ? 43 : $question.hashCode());
        String $answer = this.getAnswer();
        result = result * 59 + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    public String toString() {
        return "SecurityQnaVO(sid=" + this.getSid() + ", question=" + this.getQuestion() + ", answer=" + this.getAnswer() + ")";
    }
}
