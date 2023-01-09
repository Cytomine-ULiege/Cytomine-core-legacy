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
import be.cytomine.meta.preset.Preset
import be.cytomine.project.Project
import grails.converters.JSON
import org.restapidoc.annotation.RestApiMethod
import org.restapidoc.annotation.RestApiParam
import org.restapidoc.annotation.RestApiParams
import org.restapidoc.pojo.RestApiParamType

class RestPresetController extends RestController {

    def presetService
    def projectService

    @RestApiMethod(description = 'Get all available presets for the current project', listing = true)
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The project id')
    ])
    def listByProject() {
        Project project = projectService.read(params.id)
        if (!project) {
            responseNotFound('Preset', 'Project', params.id)
        }

        responseSuccess(presetService.list(project))
    }

    @RestApiMethod(description = 'Get a preset')
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The preset id')
    ])
    def show() {
        Preset preset = presetService.read(params.long('id'))
        if (!preset) {
            responseNotFound('Preset', params.id)
        }

        responseSuccess(preset)
    }

    @RestApiMethod(description = "Add a new preset.")
    def add() {
        add(presetService, request.JSON)
    }

    @RestApiMethod(description = 'Update a preset')
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The preset id')
    ])
    def update() {
        update(presetService, request.JSON)
    }

    @RestApiMethod(description = 'Delete a preset from a project')
    @RestApiParams(params = [
            @RestApiParam(name = 'id', type = 'long', paramType = RestApiParamType.PATH, description = 'The preset id')
    ])
    def delete() {
        delete(presetService, JSON.parse("{id : $params.id}"), null)
    }
}
