package com.hilton.stlviewer.renderer


object VertexShader {


    const val CODE = """

attribute vec3 aPosition;


uniform mat4 uMVPMatrix;


void main(){


    gl_Position =
        uMVPMatrix *
        vec4(aPosition,1.0);


}

"""


}