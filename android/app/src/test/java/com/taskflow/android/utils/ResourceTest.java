package com.taskflow.android.utils;

import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceTest {

    @Test
    public void success_createsSuccessResource() {
        Resource<String> resource = Resource.success("data");
        assertEquals(Resource.Status.SUCCESS, resource.getStatus());
        assertEquals("data", resource.getData());
        assertNull(resource.getMessage());
    }

    @Test
    public void error_createsErrorResource() {
        Resource<String> resource = Resource.error("fail", null);
        assertEquals(Resource.Status.ERROR, resource.getStatus());
        assertEquals("fail", resource.getMessage());
        assertNull(resource.getData());
    }

    @Test
    public void error_withData_preservesData() {
        Resource<String> resource = Resource.error("fail", "stale");
        assertEquals(Resource.Status.ERROR, resource.getStatus());
        assertEquals("stale", resource.getData());
        assertEquals("fail", resource.getMessage());
    }

    @Test
    public void loading_noArg_returnsLoadingWithNullData() {
        Resource<String> resource = Resource.loading();
        assertEquals(Resource.Status.LOADING, resource.getStatus());
        assertNull(resource.getData());
        assertNull(resource.getMessage());
    }

    @Test
    public void loading_withData_preservesData() {
        Resource<String> resource = Resource.loading("cached");
        assertEquals(Resource.Status.LOADING, resource.getStatus());
        assertEquals("cached", resource.getData());
    }
}
