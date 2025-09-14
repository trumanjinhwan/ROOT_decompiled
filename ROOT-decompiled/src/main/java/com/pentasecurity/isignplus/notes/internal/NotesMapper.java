/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.notes.model.NotesUserVO
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.notes.internal;

import com.pentasecurity.isignplus.core.notes.model.NotesUserVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NotesMapper {
    public NotesUserVO findUserBySid(long var1);
}
