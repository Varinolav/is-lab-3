package ru.varino.lab1.fault;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * POST /api/fault/db/off       — БД "отключена": пул не выдаёт соединения
 * POST /api/fault/db/on        — БД снова работает
 * POST /api/fault/s3/off       — S3 "отключено": загрузка файла падает
 * POST /api/fault/s3/on        — S3 снова работает
 * POST /api/fault/runtime/on   — импорт кидает RuntimeException между записью в БД и загрузкой в S3
 * POST /api/fault/runtime/off  — больше не кидает
 */
@Path("/fault")
@Produces(MediaType.TEXT_PLAIN)
public class FaultResource {
    public static volatile boolean dbDown;
    public static volatile boolean s3Down;
    public static volatile boolean runtimeError;

    @POST
    @Path("/db/{state}")
    public String db(@PathParam("state") String state) {
        dbDown = state.equals("off");
        return "db down = " + dbDown;
    }

    @POST
    @Path("/s3/{state}")
    public String s3(@PathParam("state") String state) {
        s3Down = state.equals("off");
        return "s3 down = " + s3Down;
    }

    @POST
    @Path("/runtime/{state}")
    public String runtime(@PathParam("state") String state) {
        runtimeError = state.equals("on");
        return "runtime error = " + runtimeError;
    }
}
