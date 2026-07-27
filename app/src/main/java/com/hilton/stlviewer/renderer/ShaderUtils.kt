package com.hilton.stlviewer.renderer

import android.opengl.GLES20


object ShaderUtils {


    fun loadShader(
        type: Int,
        shaderCode: String
    ): Int {


        val shader =
            GLES20.glCreateShader(type)


        GLES20.glShaderSource(
            shader,
            shaderCode
        )


        GLES20.glCompileShader(shader)



        val result =
            IntArray(1)


        GLES20.glGetShaderiv(
            shader,
            GLES20.GL_COMPILE_STATUS,
            result,
            0
        )


        if(result[0] == 0) {


            val error =
                GLES20.glGetShaderInfoLog(
                    shader
                )


            GLES20.glDeleteShader(shader)


            throw RuntimeException(
                "Shader error : $error"
            )

        }


        return shader

    }



    fun createProgram(
        vertexShaderCode: String,
        fragmentShaderCode: String
    ): Int {


        val vertexShader =
            loadShader(
                GLES20.GL_VERTEX_SHADER,
                vertexShaderCode
            )


        val fragmentShader =
            loadShader(
                GLES20.GL_FRAGMENT_SHADER,
                fragmentShaderCode
            )



        val program =
            GLES20.glCreateProgram()



        GLES20.glAttachShader(
            program,
            vertexShader
        )


        GLES20.glAttachShader(
            program,
            fragmentShader
        )



        GLES20.glLinkProgram(
            program
        )



        val linkStatus =
            IntArray(1)



        GLES20.glGetProgramiv(
            program,
            GLES20.GL_LINK_STATUS,
            linkStatus,
            0
        )



        if(linkStatus[0] == 0) {


            val error =
                GLES20.glGetProgramInfoLog(
                    program
                )


            GLES20.glDeleteProgram(
                program
            )


            throw RuntimeException(
                "Program error : $error"
            )

        }


        return program

    }


}