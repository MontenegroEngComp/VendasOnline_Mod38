package br.com.rpires.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CpfUtilTest {

    @Test
    public void aceitaCpfValidoComOuSemMascara() {
        assertTrue(CpfUtil.isValido("529.982.247-25"));
        assertTrue(CpfUtil.isValido("52998224725"));
    }

    @Test
    public void recusaCpfInvalido() {
        assertFalse(CpfUtil.isValido("529.982.247-26"));
        assertFalse(CpfUtil.isValido("111.111.111-11"));
        assertFalse(CpfUtil.isValido("123"));
        assertFalse(CpfUtil.isValido(null));
    }

    @Test
    public void formataCpf() {
        assertEquals("529.982.247-25", CpfUtil.formatar("52998224725"));
    }
}
