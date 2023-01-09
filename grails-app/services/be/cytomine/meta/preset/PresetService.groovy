package be.cytomine.meta.preset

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

import be.cytomine.command.AddCommand
import be.cytomine.command.DeleteCommand
import be.cytomine.command.EditCommand
import be.cytomine.command.Transaction
import be.cytomine.project.Project
import be.cytomine.security.SecUser
import be.cytomine.security.User
import be.cytomine.utils.ModelService
import be.cytomine.utils.Task
import grails.converters.JSON

import static org.springframework.security.acls.domain.BasePermission.READ

class PresetService extends ModelService {

    static transactional = true

    def cytomineService
    def securityACLService

    def currentDomain() {
        return Preset
    }

    def getStringParamsI18n(def domain) {
        return [domain.id, domain.project.name, domain.user.username]
    }

    Preset read(def id) {
        Preset preset = Preset.read(id)
        if (preset) {
            securityACLService.check(preset, READ)
        }

        return preset
    }

    def list(Project project) {
        return Preset.findAllByProjectAndDeletedIsNull(project)
    }

    def add(def json) {
        securityACLService.check(json.project, Project, READ)
        securityACLService.checkisNotReadOnly(json.project, Project)

        SecUser currentUser = cytomineService.getCurrentUser()
        json.user = currentUser.id

        def project = Project.read(json.project)
        def user = User.read(json.user)
        def alreadyExist = Preset.findByProjectAndUser(project, user)

        if (alreadyExist) {
            def jsonNewData = JSON.parse(alreadyExist.encodeAsJSON())
            jsonNewData.deleted = null
            return executeCommand(new EditCommand(user: currentUser), alreadyExist, jsonNewData)
        }

        return executeCommand(new AddCommand(user: currentUser), null, json)
    }

    def update(Preset domain, def jsonNewData) {
        securityACLService.check(domain.container(), READ)
        securityACLService.check(jsonNewData.project, Project, READ)
        securityACLService.checkFullOrRestrictedForOwner(domain.container(), domain.user)
        securityACLService.checkisNotReadOnly(domain.container())
        securityACLService.checkisNotReadOnly(jsonNewData.project, Project)

        return executeCommand(new EditCommand(user: cytomineService.getCurrentUser()), domain, jsonNewData)
    }

    def delete(Preset domain, Transaction transaction = null, Task task = null, boolean printMessage = true) {
        securityACLService.checkFullOrRestrictedForOwner(domain.container(), domain.user)
        SecUser currentUser = cytomineService.getCurrentUser()

        return new DeleteCommand(user: currentUser, transaction: transaction)
    }
}
