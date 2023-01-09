package be.cytomine.api.meta.preset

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

import be.cytomine.api.RestController
import be.cytomine.image.ImageInstance
import be.cytomine.meta.preset.PresetChannel
import grails.converters.JSON
import org.restapidoc.annotation.RestApiMethod
import org.restapidoc.annotation.RestApiParam
import org.restapidoc.annotation.RestApiParams
import org.restapidoc.pojo.RestApiParamType

class RestPresetChannelController extends RestController {

    def imageInstanceService
    def presetChannelService

    @RestApiMethod(description = 'Get a preset channel')
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The preset channel id')
    ])
    def show() {
        PresetChannel pc = presetChannelService.read(params.long('id'))
        if (!pc) {
            responseNotFound('PresetChannel', params.id)
        }

        responseSuccess(pc)
    }

    @RestApiMethod(description = 'Add a new preset channel')
    def add() {
        add(presetChannelService, request.JSON)
    }

    @RestApiMethod(description = 'Update a preset channel')
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The preset channel id')
    ])
    def update() {
        update(presetChannelService, request.JSON)
    }

    @RestApiMethod(description = 'Delete a preset channel')
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The preset channel id')
    ])
    def delete() {
        delete(presetChannelService, JSON.parse("{id : $params.id}"), null)
    }

    @RestApiMethod(description = 'Get all the preset channels for an image instance', listing = true)
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The image instance id')
    ])
    def listByImage() {
        ImageInstance image = imageInstanceService.read(params.id)
        if (!image) {
            responseNotFound('PresetChannel', 'ImageInstance', params.id)
        }

        responseSuccess(presetChannelService.list(image))
    }
}
