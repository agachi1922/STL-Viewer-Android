package com.hilton.stlviewer.renderer


object FragmentShader {


    const val CODE = """

precision mediump float;


void main(){


    vec3 color = vec3(
        0.2,
        0.65,
        1.0
    );


    gl_FragColor =
        vec4(
            color,
            1.0
        );


}

"""


}