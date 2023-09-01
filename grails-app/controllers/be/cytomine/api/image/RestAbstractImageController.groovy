package be.cytomine.api.image

/*
* Copyright (c) 2009-2022. Authors: see NOTICE file.
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
*      http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*/

import be.cytomine.Exception.CytomineException
import be.cytomine.api.RestController
import be.cytomine.image.AbstractImage
import be.cytomine.image.UploadedFile
import be.cytomine.project.Project
import be.cytomine.security.SecUser
import grails.converters.JSON
import org.restapidoc.annotation.*
import org.restapidoc.pojo.RestApiParamType

/**
 * Controller for abstract image
 * An abstract image can be add in n projects
 */
@RestApi(name = "Image | abstract image services", description = "Methods for managing an image. See image instance service to manage an instance of image in a project.")
class RestAbstractImageController extends RestController {

    def imagePropertiesService
    def abstractImageService
    def cytomineService
    def projectService
    def imageServerService
    def uploadedFileService

    @RestApiMethod(description="Get all image available for the current user", listing = true)
    @RestApiParams(params=[
        @RestApiParam(name="project", type="long", paramType = RestApiParamType.QUERY, description = "If set, check if image is in project or not", required=false),
    ])
    def list() {
        SecUser user = cytomineService.getCurrentUser()
        Project project = projectService.read(params.long("project"))
        def result = abstractImageService.list(user, project, params.sort, params.order, params.long('max'), params.long('offset'), searchParameters)
        responseSuccess([collection : result.data, size : result.total, offset: result.offset, perPage: result.perPage, totalPages: result.totalPages])
    }

    @RestApiMethod(description="Get all image having an instance in a project", listing = true)
    @RestApiParams(params=[
        @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The project id")
    ])
    def listByProject() {
        Project project = Project.read(params.id)
        if (project) {
            responseSuccess(abstractImageService.list(project))
        } else {
            responseNotFound("Image", "Project", params.id)
        }
    }

    @RestApiMethod(description="Get an abstract image from its uploaded file")
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The uploaded file id")
    ])
    def getByUploadedFile () {
        UploadedFile uf = uploadedFileService.read(params.long('id'))
        AbstractImage image = AbstractImage.findByUploadedFile(uf)
        if (image) {
            responseSuccess(image)
        } else {
            responseNotFound("AbstractImage", params.id)
        }
    }

    @RestApiMethod(description="Get an image")
    @RestApiParams(params=[
        @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The image id")
    ])
    def show() {
        AbstractImage image = abstractImageService.read(params.long('id'))
        if (image) {
            responseSuccess(image)
        } else {
            responseNotFound("Image", params.id)
        }
    }

    @RestApiMethod(description="Add a new image in the software. See IMS to upload an image")
    def add() {
        add(abstractImageService, request.JSON)
    }

    @RestApiMethod(description="Update an image in the software")
    @RestApiParams(params=[
        @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH,description = "The image id")
    ])
    def update() {
        update(abstractImageService, request.JSON)
    }

    @RestApiMethod(description="Delete an abstract image)")
    @RestApiParams(params=[
        @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH,description = "The image id")
    ])
    def delete() {
        delete(abstractImageService, JSON.parse("{id : $params.id}"),null)
    }


    @RestApiMethod(description="Get all unused images available for the current user", listing = true)
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.QUERY, description = "The id of abstract image"),
    ])
    def listUnused() {
        SecUser user = cytomineService.getCurrentUser()
        def result = abstractImageService.listUnused(user);
        responseSuccess(result);
    }

    @RestApiMethod(description="Show user who uploaded an image")
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The abstract image id")
    ])
    def showUploaderOfImage() {
        SecUser user = abstractImageService.getUploaderOfImage(params.long('id'))
        if (user) {
            responseSuccess(user)
        } else {
            responseNotFound("User", "Image", params.id)
        }
    }

    @RestApiMethod(description="Get a small image (thumb) for a specific image", extensions=["png", "jpg"])
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType=RestApiParamType.PATH, description="The image id"),
            @RestApiParam(name="refresh", type="boolean", paramType=RestApiParamType.QUERY, description="If true, don't take it from cache and regenerate it", required=false),
            @RestApiParam(name="maxSize", type="int", paramType=RestApiParamType.QUERY,description="The thumb max size", required = false),
            @RestApiParam(name="colormap", type="String", paramType = RestApiParamType.QUERY, description = "The absolute path of a colormap file", required=false),
            @RestApiParam(name="inverse", type="int", paramType = RestApiParamType.QUERY, description = "True if colors have to be inversed", required=false),
            @RestApiParam(name="contrast", type="float", paramType = RestApiParamType.QUERY, description = "Multiply pixels by contrast", required=false),
            @RestApiParam(name="gamma", type="float", paramType = RestApiParamType.QUERY, description = "Apply gamma correction", required=false),
            @RestApiParam(name="bits", type="int", paramType = RestApiParamType.QUERY, description = "Output bit depth per channel", required=false)
    ])
    @RestApiResponseObject(objectIdentifier = "image (bytes)")
    def thumb() {
        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
        if (abstractImage && abstractImage.referenceSlice) {
            def parameters = [:]
            parameters.format = params.format
            parameters.maxSize = params.int('maxSize',  512)
            parameters.colormap = params.colormap
            parameters.inverse = params.boolean('inverse')
            parameters.contrast = params.double('contrast')
            parameters.gamma = params.double('gamma')
            parameters.bits = (params.bits == "max") ? "max" : params.int('bits')
            String etag = request.getHeader("If-None-Match") ?: request.getHeader("if-none-match")
            responseImage(imageServerService.thumb(abstractImage, parameters, etag))
        } else {
            responseNotFound("Image", params.id)
        }
    }

    @RestApiMethod(description="Get an image (preview) for a specific image", extensions=["png", "jpg"])
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType=RestApiParamType.PATH, description="The image id"),
            @RestApiParam(name="maxSize", type="int", paramType=RestApiParamType.QUERY,description="The thumb max size", required = false),
            @RestApiParam(name="colormap", type="String", paramType = RestApiParamType.QUERY, description = "The absolute path of a colormap file", required=false),
            @RestApiParam(name="inverse", type="int", paramType = RestApiParamType.QUERY, description = "True if colors have to be inversed", required=false),
            @RestApiParam(name="contrast", type="float", paramType = RestApiParamType.QUERY, description = "Multiply pixels by contrast", required=false),
            @RestApiParam(name="gamma", type="float", paramType = RestApiParamType.QUERY, description = "Apply gamma correction", required=false),
            @RestApiParam(name="bits", type="int", paramType = RestApiParamType.QUERY, description = "Output bit depth per channel", required=false)
    ])
    @RestApiResponseObject(objectIdentifier ="image (bytes)")
    def preview() {
        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
        if (abstractImage && abstractImage.referenceSlice) {
            def parameters = [:]
            parameters.format = params.format
            parameters.maxSize = params.int('maxSize',  1024)
            parameters.colormap = params.colormap
            parameters.inverse = params.boolean('inverse')
            parameters.contrast = params.double('contrast')
            parameters.gamma = params.double('gamma')
            parameters.bits = (params.bits == "max") ? "max" : params.int('bits')
            String etag = request.getHeader("If-None-Match") ?: request.getHeader("if-none-match")
            responseImage(imageServerService.thumb(abstractImage, parameters, etag))
        } else {
            responseNotFound("Image", params.id)
        }
    }

    @RestApiMethod(description="Get available associated images", listing = true)
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH,description = "The image id")
    ])
    @RestApiResponseObject(objectIdentifier ="associated image labels")
    def associated() {
        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
        if (abstractImage) {
            def associated = imageServerService.associated(abstractImage)
            responseSuccess(associated)
        } else {
            responseNotFound("Image", params.id)
        }
    }

    @RestApiMethod(description="Get an associated image of a abstract image (e.g. label, macro, thumbnail)", extensions=["png", "jpg"])
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH,description = "The image id"),
            @RestApiParam(name="label", type="string", paramType = RestApiParamType.PATH,description = "The associated image label"),
            @RestApiParam(name="maxSize", type="int", paramType=RestApiParamType.QUERY,description="The thumb max size", required = false),
    ])
    @RestApiResponseObject(objectIdentifier = "image (bytes)")
    def label() {
        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
        if (abstractImage) {
            def parameters = [:]
            parameters.format = params.format
            parameters.label = params.label
            parameters.maxSize = params.int('maxSize', 256)
            String etag = request.getHeader("If-None-Match") ?: request.getHeader("if-none-match")
            def associatedImage = imageServerService.label(abstractImage, parameters, etag)
            responseImage(associatedImage)
        } else {
            responseNotFound("Image", params.id)
        }
    }

    def crop() {
        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
        if (abstractImage && abstractImage.referenceSlice) {
            String etag = request.getHeader("If-None-Match") ?: request.getHeader("if-none-match")
            responseImage(imageServerService.crop(abstractImage, params, false, false, etag))
        } else {
            responseNotFound("Image", params.id)
        }
    }

//    def windowUrl() {
//        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
//        if (abstractImage && abstractImage.referenceSlice) {
//            String url = imageServerService.window(abstractImage.referenceSlice, params, true)
//            responseSuccess([url : url])
//        } else {
//            responseNotFound("Image", params.id)
//        }
//    }

    def window() {
        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
        if (abstractImage && abstractImage.referenceSlice) {
            String etag = request.getHeader("If-None-Match") ?: request.getHeader("if-none-match")
            responseImage(imageServerService.window(abstractImage, params, false, etag))
        } else {
            responseNotFound("Image", params.id)
        }
    }

//    def cameraUrl() {
//        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
//        if (abstractImage && abstractImage.referenceSlice) {
//            params.withExterior = false
//            String url = imageServerService.window(abstractImage.referenceSlice, params, true)
//            responseSuccess([url : url])
//        } else {
//            responseNotFound("Image", params.id)
//        }
//    }
//
//    def camera() {
//        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
//        if (abstractImage && abstractImage.referenceSlice) {
//            params.withExterior = false
//            responseImage(imageServerService.window(abstractImage.referenceSlice, params, false))
//        } else {
//            responseNotFound("Image", params.id)
//        }
//    }

    def download() {
        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
        String url = imageServerService.downloadUri(abstractImage)
        redirect(url: url)
    }

    /**
     * Get all image servers URL for an image
     */
    @RestApiMethod(description="Get all image servers URL for an image")
    @RestApiParams(params=[
        @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH,description = "The image id"),
    ])
    @RestApiResponseObject(objectIdentifier = "URL list")
    @Deprecated
    def imageServers() {
        try {
            def id = params.long('id')
            responseSuccess(abstractImageService.imageServers(id))
        } catch (CytomineException e) {
            log.error(e)
            response([success: false, errors: e.msg], e.code)
        }
    }

    @RestApiMethod(description="Delete all previously saved image properties")
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The image id")
    ])
    @RestApiResponseObject(objectIdentifier = "empty")
    def clearProperties () {
        AbstractImage abstractImage = abstractImageService.read(params.long('id'))
        if (abstractImage) {
            imagePropertiesService.clear(abstractImage)
            responseSuccess([:])
        } else {
            responseNotFound("Image", params.id)
        }
    }

    @RestApiMethod(description="Get all image properties (metadata) from underlying file")
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The image id")
    ])
    @RestApiResponseObject(objectIdentifier = "empty")
    def populateProperties () {
        AbstractImage abstractImage = abstractImageService.read(params.long('id'))
        if (abstractImage) {
            imagePropertiesService.populate(abstractImage)
            responseSuccess([:])
        } else {
            responseNotFound("Image", params.id)
        }
    }

    @RestApiMethod(description="Fill main image field from image properties")
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The image id"),
            @RestApiParam(name="deep", type="boolean", paramType = RestApiParamType.PATH, description = "True to fill property slice fields"),
    ])
    @RestApiResponseObject(objectIdentifier = "empty")
    def extractProperties () {
        AbstractImage abstractImage = abstractImageService.read(params.long('id'))
        if (abstractImage) {
            imagePropertiesService.extractUseful(abstractImage, params.boolean('deep', false))
            responseSuccess([:])
        } else {
            responseNotFound("Image", params.id)
        }
    }

    @RestApiMethod(description="Regenerate main image field from image properties")
    @RestApiParams(params=[
            @RestApiParam(name="id", type="long", paramType = RestApiParamType.PATH, description = "The image id"),
            @RestApiParam(name="deep", type="boolean", paramType = RestApiParamType.PATH, description = "True to fill property slice fields"),
    ])
    @RestApiResponseObject(objectIdentifier = "empty")
    def regenerateProperties () {
        AbstractImage abstractImage = abstractImageService.read(params.long('id'))
        if (abstractImage) {
            imagePropertiesService.regenerate(abstractImage, params.boolean('deep', false))
            responseSuccess([:])
        } else {
            responseNotFound("Image", params.id)
        }
    }

//    def histogram() {
//        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
//        if (abstractImage) {
//            def histogram = imageServerService.imageHistogram(
//                    abstractImage, params.int("nBins", 256)
//            )
//            responseSuccess(histogram)
//        } else {
//            responseNotFound("Image", params.id)
//        }
//    }

//    def histogramBounds() {
//        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
//        if (abstractImage) {
//            def histogramBounds = imageServerService.imageHistogramBounds(abstractImage)
//            responseSuccess(histogramBounds)
//        } else {
//            responseNotFound("Image", params.id)
//        }
//    }
//
//    def channelHistograms() {
//        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
//        if (abstractImage) {
//            def histograms = imageServerService.channelHistograms(
//                    abstractImage, params.int("nBins", 256)
//            )
//            responseSuccess(histograms)
//        } else {
//            responseNotFound("Image", params.id)
//        }
//    }
//
//    def channelHistogramBounds() {
//        AbstractImage abstractImage = abstractImageService.read(params.long("id"))
//        if (abstractImage) {
//            def channelHistogramBounds = imageServerService.channelHistogramBounds(abstractImage)
//            responseSuccess(channelHistogramBounds)
//        } else {
//            responseNotFound("Image", params.id)
//        }
//    }
}
